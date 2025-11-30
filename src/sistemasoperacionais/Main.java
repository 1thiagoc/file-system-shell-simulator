package sistemasoperacionais;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

/** Main que inicia o shell do simulador */
public class Main {
    public static void main(String[] args) throws Exception {
        String journal = "journal.log";
        String fsImage = "filesystem.img";
        if (args.length >= 2) {
            journal = args[0];
            fsImage = args[1];
        }
        FileSystemSimulator fs = new FileSystemSimulator(journal, fsImage);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Shell FS Simulador iniciado. Digite 'help'.");
        String line;
        while (true) {
            System.out.print("> ");
            line = in.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) continue;
            if ("exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) break;
            try {
                if ("help".equalsIgnoreCase(line)) {
                    System.out.println("Comandos: mkdir <path>, touch <path>, ls <path>, cp <src> <dest>, mv <src> <dest>, rm <path>, rmdir <path>, exit");
                    continue;
                }
                String[] parts = line.split("\\s+");
                String cmd = parts[0];
                switch (cmd) {
                    case "mkdir": fs.createDirectory(parts[1]); System.out.println("ok"); break;
                    case "touch": fs.createFile(parts[1], new byte[0]); System.out.println("ok"); break;
                    case "ls": List<String> e = fs.listDirectory(parts.length > 1 ? parts[1] : "/"); for (String s : e) System.out.println(s); break;
                    case "cp": fs.copyFile(parts[1], parts[2]); System.out.println("ok"); break;
                    case "mv": fs.rename(parts[1], parts[2]); System.out.println("ok"); break;
                    case "rm": fs.deleteFile(parts[1]); System.out.println("ok"); break;
                    case "rmdir": fs.deleteDirectory(parts[1]); System.out.println("ok"); break;
                    default: System.out.println("Comando desconhecido. Digite 'help'.");
                }
            } catch (Exception ex) {
                System.err.println("Erro: " + ex.getMessage());
            }
        }
        System.out.println("Saindo.");
    }
}
