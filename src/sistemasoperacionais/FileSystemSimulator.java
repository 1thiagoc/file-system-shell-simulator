package sistemasoperacionais;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.Base64;

/** Simulador com snapshot (serialização) + journaling simples */
public class FileSystemSimulator {
    private FSDirectory root;
    private Journal journal;
    private Path fsImagePath;

    public FileSystemSimulator(String journalFilePath, String fsImagePath) throws IOException {
        this.journal = new Journal(journalFilePath);
        this.fsImagePath = Paths.get(fsImagePath);
        if (Files.exists(this.fsImagePath)) {
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(this.fsImagePath))) {
                Object o = ois.readObject();
                this.root = (FSDirectory) o;
            } catch (Exception ex) {
                // Se falhar ao carregar snapshot, inicializa root vazio
                this.root = new FSDirectory("/");
            }
        } else {
            this.root = new FSDirectory("/");
        }
        recoverFromJournal();
    }

    private void persistSnapshot() {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(fsImagePath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
            oos.writeObject(root);
        } catch (IOException e) {
            System.err.println("Falha ao salvar snapshot: " + e.getMessage());
        }
    }

    private void recoverFromJournal() throws IOException {
        List<JournalEntry> entries = journal.readAllEntries();
        Map<String, JournalEntry.Status> lastStatus = new HashMap<>();
        Map<String, JournalEntry> lastEntryById = new LinkedHashMap<>();
        for (JournalEntry e : entries) {
            lastStatus.put(e.getId(), e.getStatus());
            lastEntryById.put(e.getId(), e);
        }
        for (JournalEntry e : lastEntryById.values()) {
            JournalEntry.Status st = lastStatus.get(e.getId());
            if (st == JournalEntry.Status.PENDING) {
                System.out.println("Replay pending: " + e.getOperation() + " params=" + e.getParams());
                try {
                    executeOperationLine(e.getOperation(), e.getParams(), false);
                    journal.markCompleted(e.getId());
                } catch (Exception ex) {
                    System.err.println("Erro no replay: " + ex.getMessage());
                }
            }
        }
        persistSnapshot();
    }

    // utilitários
    private String[] splitPath(String path) {
        if (path == null || path.isEmpty()) return new String[0];
        String p = path;
        if (p.startsWith("/")) p = p.substring(1);
        if (p.endsWith("/")) p = p.substring(0, p.length()-1);
        if (p.isEmpty()) return new String[0];
        return p.split("/");
    }

    private FSDirectory traverseToParent(String path) {
        String[] parts = splitPath(path);
        FSDirectory cur = root;
        for (int i = 0; i < parts.length - 1; i++) {
            FSObject o = cur.getEntry(parts[i]);
            if (o == null) {
                FSDirectory d = new FSDirectory(parts[i]);
                cur.addEntry(parts[i], d);
                cur = d;
            } else if (o instanceof FSDirectory) {
                cur = (FSDirectory) o;
            } else {
                throw new RuntimeException("Caminho inválido: parte '" + parts[i] + "' é arquivo");
            }
        }
        return cur;
    }

    private String lastName(String path) {
        String[] parts = splitPath(path);
        if (parts.length == 0) return "/";
        return parts[parts.length - 1];
    }

    private void executeOperationLine(String operation, String params, boolean doSnapshot) throws IOException {
        Map<String,String> map = parseParams(params);
        switch(operation) {
            case "CREATE_FILE": internalCreateFile(map.get("path"), map.get("content"), doSnapshot); break;
            case "DELETE_FILE": internalDeleteFile(map.get("path"), doSnapshot); break;
            case "RENAME": internalRename(map.get("src"), map.get("dest"), doSnapshot); break;
            case "CREATE_DIR": internalCreateDir(map.get("path"), doSnapshot); break;
            case "DELETE_DIR": internalDeleteDir(map.get("path"), doSnapshot); break;
            case "COPY_FILE": internalCopyFile(map.get("src"), map.get("dest"), doSnapshot); break;
            default: throw new IllegalArgumentException("Operação desconhecida: " + operation);
        }
    }

    private Map<String,String> parseParams(String params) {
        Map<String,String> map = new HashMap<>();
        if (params == null || params.isEmpty()) return map;
        String[] parts = params.split(";");
        for (String p : parts) {
            int idx = p.indexOf('=');
            if (idx > 0) {
                String k = p.substring(0, idx);
                String v = p.substring(idx+1);
                map.put(k, v);
            }
        }
        return map;
    }

    // internos
    private void internalCreateFile(String path, String base64Content, boolean doSnapshot) throws IOException {
        FSDirectory parent = traverseToParent(path);
        String name = lastName(path);
        byte[] content = (base64Content == null || base64Content.isEmpty()) ? new byte[0] : Base64.getDecoder().decode(base64Content);
        FSFile f = new FSFile(name, content);
        parent.addEntry(name, f);
        if (doSnapshot) persistSnapshot();
    }

    private void internalDeleteFile(String path, boolean doSnapshot) throws IOException {
        FSDirectory parent = traverseToParent(path);
        String name = lastName(path);
        FSObject obj = parent.getEntry(name);
        if (obj == null) throw new RuntimeException("Arquivo não encontrado: " + path);
        if (obj instanceof FSDirectory) throw new RuntimeException("Caminho é diretório: " + path);
        parent.removeEntry(name);
        if (doSnapshot) persistSnapshot();
    }

    private void internalRename(String src, String dest, boolean doSnapshot) throws IOException {
        FSDirectory parentSrc = traverseToParent(src);
        String nameSrc = lastName(src);
        FSObject obj = parentSrc.getEntry(nameSrc);
        if (obj == null) throw new RuntimeException("Origem não encontrada: " + src);
        parentSrc.removeEntry(nameSrc);

        FSDirectory parentDest = traverseToParent(dest);
        String nameDest = lastName(dest);
        obj.setName(nameDest);
        parentDest.addEntry(nameDest, obj);
        if (doSnapshot) persistSnapshot();
    }

    private void internalCreateDir(String path, boolean doSnapshot) throws IOException {
        FSDirectory parent = traverseToParent(path);
        String name = lastName(path);
        FSDirectory d = new FSDirectory(name);
        parent.addEntry(name, d);
        if (doSnapshot) persistSnapshot();
    }

    private void internalDeleteDir(String path, boolean doSnapshot) throws IOException {
        FSDirectory parent = traverseToParent(path);
        String name = lastName(path);
        FSObject obj = parent.getEntry(name);
        if (obj == null) throw new RuntimeException("Diretório não encontrado: " + path);
        if (!(obj instanceof FSDirectory)) throw new RuntimeException("Caminho não é diretório: " + path);
        FSDirectory d = (FSDirectory) obj;
        if (!d.isEmpty()) throw new RuntimeException("Diretório não está vazio: " + path);
        parent.removeEntry(name);
        if (doSnapshot) persistSnapshot();
    }

    private void internalCopyFile(String src, String dest, boolean doSnapshot) throws IOException {
        FSDirectory parentSrc = traverseToParent(src);
        String nameSrc = lastName(src);
        FSObject obj = parentSrc.getEntry(nameSrc);
        if (obj == null || !(obj instanceof FSFile)) throw new RuntimeException("Arquivo fonte inválido: " + src);
        FSFile srcFile = (FSFile) obj;
        FSDirectory parentDest = traverseToParent(dest);
        String nameDest = lastName(dest);
        FSFile copy = new FSFile(nameDest, srcFile.getContent());
        parentDest.addEntry(nameDest, copy);
        if (doSnapshot) persistSnapshot();
    }

    // journaling wrapper
    private void performOperationWithJournal(String opName, String params) throws IOException {
        JournalEntry e = new JournalEntry(opName, params);
        journal.appendEntry(e);
        try {
            executeOperationLine(opName, params, true);
            journal.markCompleted(e.getId());
        } catch (RuntimeException ex) {
            throw ex;
        }
    }

    // públicos
    public void createFile(String path, byte[] content) throws IOException {
        String base64 = content == null ? "" : Base64.getEncoder().encodeToString(content);
        String params = "path=" + path + ";content=" + base64;
        performOperationWithJournal("CREATE_FILE", params);
    }

    public void deleteFile(String path) throws IOException { performOperationWithJournal("DELETE_FILE", "path=" + path); }
    public void rename(String src, String dest) throws IOException { performOperationWithJournal("RENAME", "src=" + src + ";dest=" + dest); }
    public void createDirectory(String path) throws IOException { performOperationWithJournal("CREATE_DIR", "path=" + path); }
    public void deleteDirectory(String path) throws IOException { performOperationWithJournal("DELETE_DIR", "path=" + path); }
    public void copyFile(String src, String dest) throws IOException { performOperationWithJournal("COPY_FILE", "src=" + src + ";dest=" + dest); }

    public List<String> listDirectory(String path) {
        String[] parts = splitPath(path);
        FSDirectory cur = root;
        for (String p : parts) {
            FSObject o = cur.getEntry(p);
            if (o == null) throw new RuntimeException("Caminho não encontrado: " + path);
            if (!(o instanceof FSDirectory)) throw new RuntimeException("Caminho não é diretório: " + path);
            cur = (FSDirectory) o;
        }
        return cur.listNames();
    }
}
