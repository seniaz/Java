import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Компілює java-файл під час роботи програми через javax.tools.JavaCompiler.
 */
public class ModuleCompiler {
    private final JavaCompiler compiler;

    public ModuleCompiler() {
        compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException(
                    "Java compiler not found. Run the program with a JDK, not a JRE.");
        }
    }

    /** @return true, якщо компіляція пройшла без помилок */
    public boolean compile(Path sourceFile, Path outputDir) throws IOException {
        Files.createDirectories(outputDir);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        try (StandardJavaFileManager fileManager =
                     compiler.getStandardFileManager(diagnostics, null, null)) {
            Iterable<? extends JavaFileObject> units =
                    fileManager.getJavaFileObjects(sourceFile.toFile());
            List<String> options = List.of("-d", outputDir.toString());

            boolean success = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();

            for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                System.out.printf("  [%s] line %d: %s%n",
                        d.getKind(), d.getLineNumber(), d.getMessage(null));
            }
            return success;
        }
    }
}
