package game.execution;

/**
 * Main facade for the code execution system.
 * This is the PRIMARY interface that other teams will use!
 *
 * Coordinates: Template → Compile → Load → Execute
 *
 * @author Your Team
 * @version 1.0
 */
public class CodeExecutionEngine {

    // ========== FIELDS ==========

    private CodeCompiler compiler;
    private DynamicClassLoader classLoader;
    private SandboxedRunner runner;


    // ========== CONSTRUCTORS ==========

    /**
     * Creates a new CodeExecutionEngine with default settings.
     * Default timeout: 5 seconds
     */
    public CodeExecutionEngine() {
        this.compiler = new CodeCompiler();
        this.classLoader = new DynamicClassLoader();
        this.runner = new SandboxedRunner();
    }

    /**
     * Creates a CodeExecutionEngine with custom timeout.
     *
     * @param timeoutMs Execution timeout in milliseconds
     */
    public CodeExecutionEngine(long timeoutMs) {
        this.compiler = new CodeCompiler();
        this.classLoader = new DynamicClassLoader();
        this.runner = new SandboxedRunner(timeoutMs);
    }


    // ========== MAIN EXECUTION METHODS ==========

    /**
     * Complete workflow: Template → Compile → Load → Execute
     *
     * THIS IS THE MAIN METHOD OTHER TEAMS WILL USE!
     *
     * @param playerCode The code written by the player
     * @param methodToTest The method to execute (e.g., "jump")
     * @return ExecutionResult with success/failure and details
     */
    public ExecutionResult executePlayerCode(String playerCode, String methodToTest) {
        return executePlayerCode(playerCode, methodToTest, "PlayerActions", true);
    }

    /**
     * Execute player code with custom base class.
     *
     * @param playerCode The code written by the player
     * @param methodToTest The method to execute
     * @param baseClassName Base class to extend (or null for none)
     * @return ExecutionResult
     */
    public ExecutionResult executePlayerCode(String playerCode, String methodToTest,
                                             String baseClassName) {
        return executePlayerCode(playerCode, methodToTest, baseClassName, true);
    }

    /**
     * Execute player code with full control.
     *
     * @param playerCode The code written by the player
     * @param methodToTest The method to execute
     * @param baseClassName Base class to extend
     * @param captureOutput Whether to capture System.out
     * @return ExecutionResult
     */
    public ExecutionResult executePlayerCode(String playerCode, String methodToTest,
                                             String baseClassName, boolean captureOutput) {

        // STEP 1: Wrap code in template
        CodeTemplate template = new CodeTemplate(playerCode, baseClassName);
        String sourceCode = template.generateSourceCode();
        String className = template.getFullClassName();

        // STEP 2: Compile
        ExecutionResult compileResult = compiler.compile(className, sourceCode);
        if (!compileResult.isSuccess()) {
            return compileResult; // Return compilation errors
        }

        // STEP 3: Get bytecode
        byte[] bytecode = compiler.getCompiledBytecode(className);
        if (bytecode == null) {
            return ExecutionResult.failure("Failed to retrieve compiled bytecode");
        }

        try {
            // STEP 4: Load class
            Class<?> clazz = classLoader.loadClassFromBytes(className, bytecode);
            Object instance = classLoader.createInstance(clazz);

            // STEP 5: Execute in sandbox
            ExecutionResult execResult;
            if (captureOutput) {
                execResult = runner.executeWithOutputCapture(instance, methodToTest);
            } else {
                execResult = runner.execute(instance, methodToTest);
            }

            return execResult;

        } catch (Exception e) {
            return ExecutionResult.failure(
                    "Class loading/instantiation error: " + e.getMessage(),
                    e
            );
        }
    }


    // ========== EXECUTE WITH PARAMETERS ==========

    /**
     * Execute method with custom parameters.
     *
     * Example: player writes "public int add(int a, int b) { return a + b; }"
     * Call: engine.executePlayerCode(code, "add", new Class<?>[]{int.class, int.class}, new Object[]{5, 3})
     *
     * @param playerCode The code written by the player
     * @param methodToTest The method to execute
     * @param paramTypes Parameter types
     * @param args Arguments to pass
     * @return ExecutionResult
     */
    public ExecutionResult executePlayerCode(String playerCode, String methodToTest,
                                             Class<?>[] paramTypes, Object[] args) {

        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        String sourceCode = template.generateSourceCode();
        String className = template.getFullClassName();

        ExecutionResult compileResult = compiler.compile(className, sourceCode);
        if (!compileResult.isSuccess()) {
            return compileResult;
        }

        byte[] bytecode = compiler.getCompiledBytecode(className);

        try {
            Class<?> clazz = classLoader.loadClassFromBytes(className, bytecode);
            Object instance = classLoader.createInstance(clazz);

            return runner.execute(instance, methodToTest, paramTypes, args);

        } catch (Exception e) {
            return ExecutionResult.failure(
                    "Execution setup error: " + e.getMessage(),
                    e
            );
        }
    }


    // ========== GET COMPILED INSTANCE (For Reflection) ==========

    /**
     * Gets the compiled instance for reflection-based checking.
     *
     * Used by TaskChecker to verify:
     * - Method signatures
     * - Return types
     * - Parameter types
     * - Class structure
     *
     * @param playerCode The code written by the player
     * @return Compiled and instantiated object
     * @throws Exception if compilation or loading fails
     */
    public Object getCompiledInstance(String playerCode) throws Exception {
        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        String sourceCode = template.generateSourceCode();
        String className = template.getFullClassName();

        ExecutionResult compileResult = compiler.compile(className, sourceCode);
        if (!compileResult.isSuccess()) {
            throw new Exception("Compilation failed: " + compileResult.getErrorMessage());
        }

        byte[] bytecode = compiler.getCompiledBytecode(className);
        Class<?> clazz = classLoader.loadClassFromBytes(className, bytecode);
        return classLoader.createInstance(clazz);
    }

    /**
     * Gets the compiled class (without instantiation).
     *
     * @param playerCode The code written by the player
     * @return Compiled Class object
     * @throws Exception if compilation or loading fails
     */
    public Class<?> getCompiledClass(String playerCode) throws Exception {
        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        String sourceCode = template.generateSourceCode();
        String className = template.getFullClassName();

        ExecutionResult compileResult = compiler.compile(className, sourceCode);
        if (!compileResult.isSuccess()) {
            throw new Exception("Compilation failed: " + compileResult.getErrorMessage());
        }

        byte[] bytecode = compiler.getCompiledBytecode(className);
        return classLoader.loadClassFromBytes(className, bytecode);
    }


    // ========== CONFIGURATION METHODS ==========

    /**
     * Sets execution timeout.
     *
     * @param timeoutMs Timeout in milliseconds
     */
    public void setExecutionTimeout(long timeoutMs) {
        runner.setTimeoutMs(timeoutMs);
    }

    /**
     * Gets current execution timeout.
     *
     * @return Timeout in milliseconds
     */
    public long getExecutionTimeout() {
        return runner.getTimeoutMs();
    }

    /**
     * Checks if compiler is available.
     * Important: Returns false if running JRE instead of JDK.
     *
     * @return true if compiler is available
     */
    public boolean isCompilerAvailable() {
        return compiler.isCompilerAvailable();
    }

    /**
     * Gets the number of loaded classes.
     * Useful for debugging and monitoring.
     *
     * @return Number of classes loaded by this engine
     */
    public int getLoadedClassCount() {
        return classLoader.getLoadedClassCount();
    }


    // ========== OVERRIDE METHODS ==========

    @Override
    public String toString() {
        return "CodeExecutionEngine{" +
                "timeout=" + runner.getTimeoutMs() + "ms, " +
                "loadedClasses=" + classLoader.getLoadedClassCount() +
                "}";
    }
}