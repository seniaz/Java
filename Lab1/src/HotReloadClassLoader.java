import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Власний завантажувач класів.
 * Клас, що перезавантажується (TestModule), читається напряму з .class-файлу
 * і визначається через defineClass() БЕЗ делегування батьківському завантажувачу.
 * Усі інші класи (String, Object, ...) завантажуються стандартно через батька.
 * На кожну нову версію створюється новий екземпляр завантажувача, тому JVM
 * отримує новий об'єкт Class, а стара версія стає доступною для збирача сміття.
 */
public class HotReloadClassLoader extends ClassLoader {
    private final Path classesDir;
    private final String reloadableClassName;

    public HotReloadClassLoader(Path classesDir, String reloadableClassName, ClassLoader parent) {
        super(parent);
        this.classesDir = classesDir;
        this.reloadableClassName = reloadableClassName;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (!name.equals(reloadableClassName)) {
            return super.loadClass(name, resolve); // стандартна модель делегування
        }
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                loaded = findClass(name);
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        Path classFile = classesDir.resolve(name.replace('.', '/') + ".class");
        try {
            byte[] bytecode = Files.readAllBytes(classFile);
            return defineClass(name, bytecode, 0, bytecode.length);
        } catch (IOException e) {
            throw new ClassNotFoundException("Cannot read " + classFile, e);
        }
    }
}
