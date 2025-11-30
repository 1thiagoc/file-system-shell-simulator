package sistemasoperacionais;

import java.io.Serializable;

/** Classe abstrata comum para arquivo e diretório */
public abstract class FSObject implements Serializable {
    protected String name;
    protected long createdAt;
    protected long modifiedAt;

    public FSObject(String name) {
        this.name = name;
        this.createdAt = System.currentTimeMillis();
        this.modifiedAt = this.createdAt;
    }

    public String getName() { return name; }
    public long getCreatedAt() { return createdAt; }
    public long getModifiedAt() { return modifiedAt; }

    public void setName(String name) {
        this.name = name;
        this.modifiedAt = System.currentTimeMillis();
    }
}