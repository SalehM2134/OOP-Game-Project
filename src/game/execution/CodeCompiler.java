package game.execution;

import javax.tools.*;
import java.io.*;
import java.net.URI;
import java.util.*;

/**
 * Compiles Java source code using the Java Compiler API.
 * Compiles code in-memory without writing files to disk.
 *
 * Features:
 * - In-memory compilation
 * - Captures compilation errors with line numbers
 * - Stores bytecode for dynamic class loading
 * - Handles multiple classes if needed
 *
 * @author Your Team
 * @version 1.0
 */
public class CodeCompiler {

    // ========== FIELDS ==========

    /**
     * The Java compiler instance from the JDK
     */
    private JavaCompiler compiler;

    /**
     * Collects diagnostic information (errors, warnings)
     */
    private DiagnosticCollector<JavaFileObject> diagnostics;

    /**
     * Custom file manager that stores compiled classes in memory
     */
    private ByteArrayClassManager classManager;


    // ========== CONSTRUCTOR ==========

    /**
     * Creates a new CodeCompiler instance.
     * Initializes the Java Compiler API.
     *
     * @throws RuntimeException if Java Compiler is not available (running JRE instead of JDK)
     */
    public CodeCompiler() {
        this.compiler = ToolProvider.getSystemJavaCompiler();

        if (compiler == null) {
            throw new RuntimeException(
                    "❌ Java Compiler not available!\n" +
                            "Make sure you're running with JDK, not JRE.\n" +
                            "In IntelliJ: File → Project Structure → Project SDK → Select JDK"
            );
        }

        this.diagnostics = new DiagnosticCollector<>();
    }


    // ========== MAIN COMPILATION METHOD ==========

    /**
     * Compiles Java source code and returns the result.
     *
     * @param className Fully qualified class name (e.g., "game.player.PlayerCode")
     * @param sourceCode The complete Java source code as a String
     * @return ExecutionResult indicating success or failure with error messages
     */
    public ExecutionResult compile(String className, String sourceCode) {
        try {
            // Clear previous diagnostics
            diagnostics = new DiagnosticCollector<>();

            // Create standard file manager
            StandardJavaFileManager standardFileManager =
                    compiler.getStandardFileManager(diagnostics, null, null);

            // Wrap it with our custom in-memory manager
            classManager = new ByteArrayClassManager(standardFileManager);

            // Create in-memory source file
            JavaFileObject sourceFile = new StringJavaFileObject(className, sourceCode);

            // Prepare compilation task
            Iterable<? extends JavaFileObject> compilationUnits = Arrays.asList(sourceFile);

            JavaCompiler.CompilationTask task = compiler.getTask(
                    null,                    // Writer for compiler output (null = System.err)
                    classManager,            // File manager
                    diagnostics,             // Diagnostic collector
                    null,                    // Compiler options
                    null,                    // Classes for annotation processing
                    compilationUnits         // Source files to compile
            );

            // Execute compilation
            boolean success = task.call();

            if (success) {
                return ExecutionResult.success("✅ Compilation successful");
            } else {
                String errors = formatCompilationErrors();
                return ExecutionResult.failure("❌ Compilation failed:\n\n" + errors);
            }

        } catch (Exception e) {
            return ExecutionResult.failure(
                    "❌ Compilation exception: " + e.getMessage(),
                    e
            );
        }
    }


    // ========== HELPER METHODS ==========

    /**
     * Retrieves the compiled bytecode for a class.
     *
     * @param className Fully qualified class name
     * @return Byte array containing the .class file, or null if not found
     */
    public byte[] getCompiledBytecode(String className) {
        if (classManager != null) {
            return classManager.getClassBytes(className);
        }
        return null;
    }

    /**
     * Formats compilation errors into a user-friendly string.
     * Shows line numbers and error messages.
     *
     * @return Formatted error messages
     */
    private String formatCompilationErrors() {
        StringBuilder sb = new StringBuilder();

        for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
            // Get error severity
            String severity = "";
            switch (diagnostic.getKind()) {
                case ERROR:
                    severity = "ERROR";
                    break;
                case WARNING:
                    severity = "WARNING";
                    break;
                case MANDATORY_WARNING:
                    severity = "MANDATORY_WARNING";
                    break;
                case NOTE:
                    severity = "NOTE";
                    break;
                default:
                    severity = "OTHER";
            }

            // Format: [ERROR] Line 5: ';' expected
            sb.append("[").append(severity).append("] ");

            if (diagnostic.getLineNumber() != Diagnostic.NOPOS) {
                sb.append("Line ").append(diagnostic.getLineNumber()).append(": ");
            }

            sb.append(diagnostic.getMessage(null));
            sb.append("\n");
        }

        return sb.toString().trim();
    }

    /**
     * Checks if the compiler is available.
     *
     * @return true if compiler is available
     */
    public boolean isCompilerAvailable() {
        return compiler != null;
    }

    /**
     * Gets the list of compilation diagnostics.
     *
     * @return List of diagnostics
     */
    public List<Diagnostic<? extends JavaFileObject>> getDiagnostics() {
        return diagnostics.getDiagnostics();
    }


    // ========== INNER CLASS: StringJavaFileObject ==========

    /**
     * Represents an in-memory Java source file.
     * Stores source code as a String instead of reading from disk.
     */
    private static class StringJavaFileObject extends SimpleJavaFileObject {

        private final String sourceCode;

        /**
         * Creates an in-memory Java source file.
         *
         * @param className Fully qualified class name
         * @param sourceCode The Java source code
         */
        public StringJavaFileObject(String className, String sourceCode) {
            super(
                    URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension),
                    Kind.SOURCE
            );
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }


    // ========== INNER CLASS: ByteArrayClassManager ==========

    /**
     * Custom JavaFileManager that stores compiled classes in memory.
     * Instead of writing .class files to disk, stores them as byte arrays.
     */
    private static class ByteArrayClassManager extends ForwardingJavaFileManager<StandardJavaFileManager> {

        /**
         * Maps class names to their compiled bytecode
         */
        private Map<String, ByteArrayJavaClass> classBytes = new HashMap<>();

        /**
         * Creates a ByteArrayClassManager.
         *
         * @param fileManager The standard file manager to wrap
         */
        public ByteArrayClassManager(StandardJavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(
                Location location,
                String className,
                JavaFileObject.Kind kind,
                FileObject sibling) throws IOException {

            // Create in-memory class file
            ByteArrayJavaClass classFile = new ByteArrayJavaClass(className, kind);
            classBytes.put(className, classFile);
            return classFile;
        }

        /**
         * Retrieves compiled bytecode for a class.
         *
         * @param className Fully qualified class name
         * @return Byte array of compiled class, or null if not found
         */
        public byte[] getClassBytes(String className) {
            ByteArrayJavaClass classFile = classBytes.get(className);
            return classFile != null ? classFile.getBytes() : null;
        }

        /**
         * Gets all compiled class names.
         *
         * @return Set of class names
         */
        public Set<String> getCompiledClassNames() {
            return classBytes.keySet();
        }
    }


    // ========== INNER CLASS: ByteArrayJavaClass ==========

    /**
     * Represents an in-memory compiled .class file.
     * Stores bytecode in a ByteArrayOutputStream instead of writing to disk.
     */
    private static class ByteArrayJavaClass extends SimpleJavaFileObject {

        private ByteArrayOutputStream outputStream;

        /**
         * Creates an in-memory .class file.
         *
         * @param className Fully qualified class name
         * @param kind File kind (usually CLASS)
         */
        public ByteArrayJavaClass(String className, Kind kind) {
            super(
                    URI.create("bytes:///" + className.replace('.', '/') + kind.extension),
                    kind
            );
            outputStream = new ByteArrayOutputStream();
        }

        @Override
        public OutputStream openOutputStream() throws IOException {
            return outputStream;
        }

        /**
         * Gets the compiled bytecode.
         *
         * @return Byte array containing the .class file
         */
        public byte[] getBytes() {
            return outputStream.toByteArray();
        }
    }


    // ========== OVERRIDE METHODS ==========

    @Override
    public String toString() {
        return "CodeCompiler{" +
                "compilerAvailable=" + isCompilerAvailable() +
                ", compiledClasses=" + (classManager != null ? classManager.getCompiledClassNames().size() : 0) +
                "}";
    }
}