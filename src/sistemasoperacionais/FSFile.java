package sistemasoperacionais;

import java.io.Serializable;
import java.util.Arrays;

/** Representa um arquivo com conteúdo em bytes */
public class FSFile extends FSObject implements Serializable {
    private byte[] content;

    public FSFile(String name, byte[] content) {
        super(name);
        this.content = content == null ? new byte[0] : Arrays.copyOf(content, content.length);
    }

    public int getSize() { return content.length; }
    public byte[] getContent() { return Arrays.copyOf(content, content.length); }

    public void setContent(byte[] newContent) {
        this.content = newContent == null ? new byte[0] : Arrays.copyOf(newContent, newContent.length);
        this.modifiedAt = System.currentTimeMillis();
    }
}
