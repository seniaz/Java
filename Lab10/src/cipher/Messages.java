package cipher;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Тексти інтерфейсу з ResourceBundle.
 * Файли лежать у resources/location/messages_*.properties.
 */
public class Messages {
    private static final String BUNDLE = "location.messages";
    private ResourceBundle bundle;

    public Messages(Locale locale) {
        setLocale(locale);
    }

    public void setLocale(Locale locale) {
        bundle = ResourceBundle.getBundle(BUNDLE, locale);
    }

    public Locale getLocale() {
        return bundle.getLocale();
    }

    public String get(String key) {
        return bundle.getString(key);
    }

    public String format(String key, Object... args) {
        return new MessageFormat(bundle.getString(key), bundle.getLocale()).format(args);
    }
}
