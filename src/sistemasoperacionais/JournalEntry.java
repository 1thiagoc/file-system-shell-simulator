package sistemasoperacionais;

import java.io.Serializable;
import java.util.UUID;

/** Representa uma entrada do journal em memória (serializa em linha de texto) */
public class JournalEntry implements Serializable {
    public enum Status { PENDING, COMPLETED }

    private String id;
    private long timestamp;
    private String operation;
    private String params;
    private Status status;

    public JournalEntry(String operation, String params) {
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.operation = operation;
        this.params = params == null ? "" : params;
        this.status = Status.PENDING;
    }

    public JournalEntry(String id, long timestamp, String operation, String params, Status status) {
        this.id = id; this.timestamp = timestamp; this.operation = operation; this.params = params; this.status = status;
    }

    public String getId() { return id; }
    public String getOperation() { return operation; }
    public String getParams() { return params; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }

    public String toLine() {
        String safeParams = params.replace("|", "%7C");
        return String.format("%s|%d|%s|%s|%s", id, timestamp, operation, status.name(), safeParams);
    }

    public static JournalEntry fromLine(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length < 5) return null;
        String id = parts[0];
        long ts = Long.parseLong(parts[1]);
        String op = parts[2];
        Status st = Status.valueOf(parts[3]);
        String params = parts[4].replace("%7C", "|");
        return new JournalEntry(id, ts, op, params, st);
    }
}
