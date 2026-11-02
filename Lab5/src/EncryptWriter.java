import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;

/** Фільтр-потік, який під час запису замінює кожен символ на символ з кодом, більшим на код ключа. */
public class EncryptWriter extends FilterWriter {
    private final char key;

    public EncryptWriter(Writer out, char key) {
        super(out);
        this.key = key;
    }

    @Override
    public void write(int c) throws IOException {
        super.write((char) (c + key));
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            write(cbuf[i]);
        }
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        write(str.toCharArray(), off, len);
    }
}
