package cipher;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.logging.Logger;

/**
 * Фільтр символьного потоку: кожен символ замінюється на символ,
 * код якого більший на код ключового символу.
 */
public class EncryptingWriter extends FilterWriter {
    private static final Logger LOG = Logger.getLogger(EncryptingWriter.class.getName());
    private final char key;

    public EncryptingWriter(Writer out, char key) {
        super(out);
        this.key = key;
    }

    static char shift(char c, char key) {
        return (char) (c + key); // переповнення char дає циклічний зсув за модулем 65536
    }

    @Override
    public void write(int c) throws IOException {
        char enc = shift((char) c, key);
        LOG.finest(() -> "encrypt " + (int) c + " -> " + (int) enc); // нижче рівня логера: не дійде нікуди
        super.write(enc);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            write(cbuf[i]);
        }
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            write(str.charAt(i));
        }
    }
}
