package sistemasoperacionais;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Journal simples: append de linhas; markCompleted escreve linha MARK_COMPLETE */
public class Journal {
    private Path journalPath;

    public Journal(String journalFile) throws IOException {
        this.journalPath = Paths.get(journalFile);
        if (!Files.exists(journalPath)) Files.createFile(journalPath);
    }

    public synchronized void appendEntry(JournalEntry entry) throws IOException {
        String line = entry.toLine() + System.lineSeparator();
        Files.write(journalPath, line.getBytes(), StandardOpenOption.APPEND);
    }

    public synchronized void markCompleted(String id) throws IOException {
        String line = String.format("%s|%d|MARK_COMPLETE|COMPLETED|", id, System.currentTimeMillis()) + System.lineSeparator();
        Files.write(journalPath, line.getBytes(), StandardOpenOption.APPEND);
    }

    public List<JournalEntry> readAllEntries() throws IOException {
        List<JournalEntry> list = new ArrayList<>();
        List<String> lines = Files.readAllLines(journalPath);
        for (String l : lines) {
            JournalEntry e = JournalEntry.fromLine(l);
            if (e != null) list.add(e);
        }
        return list;
    }
}
