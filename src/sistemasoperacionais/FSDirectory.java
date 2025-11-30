package sistemasoperacionais;

import java.io.Serializable;
import java.util.*;

/** Diretório com mapa nome -> FSObject */
public class FSDirectory extends FSObject implements Serializable {
    private Map<String, FSObject> entries = new HashMap<>();

    public FSDirectory(String name) { super(name); }

    public void addEntry(String name, FSObject obj) {
        entries.put(name, obj);
        this.modifiedAt = System.currentTimeMillis();
    }

    public void removeEntry(String name) {
        entries.remove(name);
        this.modifiedAt = System.currentTimeMillis();
    }

    public FSObject getEntry(String name) { return entries.get(name); }

    public List<String> listNames() {
        List<String> l = new ArrayList<>(entries.keySet());
        Collections.sort(l);
        return l;
    }

    public boolean isEmpty() { return entries.isEmpty(); }
}
