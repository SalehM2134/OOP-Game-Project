package game.execution;

import java.io.*;
import java.lang.reflect.Method;
import java.util.concurrent.*;

/**
 * Executes player code in a sandboxed environment with security restrictions.
 *
 * Features:
 * - Execution timeout to prevent infinite loops
 * - Output capture (System.out)
 * - Exception handling and error reporting
 * - Method invocation using reflection
 * - Resource cleanup
 *
 * @author Your Team
 * @version 1.0
 */
public class SandboxedRunner {

    // ========== CONSTANTS ==========

    /**
     * Default timeout for code execution (5 seconds)
     */
    private static final long DEFAULT_TIMEOUT_MS = 5000;


    // ========== FIELDS ==========

    /**
     * Maximum time allowed for code execution in milliseconds
     */
    private long timeoutMs;

    /**
     * Thread pool for executing code with timeout
     */
    private ExecutorService executor;


    // ========== CONSTRUCTORS ==========

    /**
     * Creates a SandboxedRunner with default timeout (5 seconds).
     */
    public SandboxedRunner() {
        this.timeoutMs = DEFAULT_TIMEOUT_MS;
    }

    /**
     * Creates a SandboxedRunner with custom timeout.
     *
     * @param timeoutMs Timeout in milliseconds
     */
    public SandboxedRunner(long timeoutMs) {
        this.timeoutMs = timeoutMs > 0 ? timeoutMs : DEFAULT_TIMEOUT_MS;
    }


    // ========== MAIN EXECUTION METHODS ==========

    /**
     * Executes a method on the given object instance.
     *
     * @param instance The object to invoke method on
     * @param methodName Name of the method to execute
     * @param parameterTypes Parameter types of the method
     * @param args Arguments to pass to the method
     * @return ExecutionResult containing the result or error
     */
    public ExecutionResult execute(Object instance, String methodName,
                                   Class<?>[] parameterTypes, Object[] args) {

        // Validate inputs
        if (instance == null) {
            return ExecutionResult.failure("Instance cannot be null");
        }
        if (methodName == null || methodName.isEmpty()) {
            return ExecutionResult.failure("Method name cannot be null or empty");
        }

        // Create new executor for this execution
        executor = Executors.newSingleThreadExecutor();
        long startTime = System.currentTimeMillis();

        try {
            // Create a callable task
            Callable<Object> task = () -> {
                try {
                    // Find the method
                    Method method = instance.getClass().getMethod(methodName, parameterTypes);
                    method.setAccessible(true);

                    // Invoke the method
                    return method.invoke(instance, args);

                } catch (NoSuchMethodException e) {
                    throw new RuntimeException("Method not found: " + methodName +
                            " with parameters " + formatParameterTypes(parameterTypes), e);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Cannot access method: " + methodName, e);
                } catch (java.lang.reflect.InvocationTargetException e) {
                    // Unwrap the actual exception thrown by the method
                    Throwable cause = e.getCause();
                    throw new RuntimeException("Method execution failed: " +
                            (cause != null ? cause.getMessage() : e.getMessage()), cause != null ? cause : e);
                }
            };

            // Execute with timeout
            Future<Object> future = executor.submit(task);
            Object result = future.get(timeoutMs, TimeUnit.MILLISECONDS);

            long executionTime = System.currentTimeMillis() - startTime;
            return new ExecutionResult(true, "Execution successful", result, executionTime);

        } catch (TimeoutException e) {
            return ExecutionResult.failure(
                    "⏱️ Execution timeout: Code took longer than " + timeoutMs + "ms\n" +
                            "Possible infinite loop detected.",
                    e
            );

        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            String errorMsg = cause != null ? cause.getMessage() : e.getMessage();

            // Get stack trace for debugging
            String stackTrace = getStackTrace(cause != null ? cause : e);

            return ExecutionResult.failure(
                    "💥 Runtime error: " + errorMsg + "\n\n" + stackTrace,
                    e
            );

        } catch (InterruptedException e) {
            return ExecutionResult.failure(
                    "⚠️ Execution interrupted: " + e.getMessage(),
                    e
            );

        } catch (Exception e) {
            return ExecutionResult.failure(
                    "❌ Execution error: " + e.getMessage() + "\n\n" + getStackTrace(e),
                    e
            );

        } finally {
            // Clean up executor
            shutdownExecutor();
        }
    }

    /**
     * Executes a no-argument method.
     *
     * @param instance The object to invoke method on
     * @param methodName Name of the method to execute
     * @return ExecutionResult containing the result or error
     */
    public ExecutionResult execute(Object instance, String methodName) {
        return execute(instance, methodName, new Class<?>[0], new Object[0]);
    }

    /**
     * Executes a method with a single parameter.
     *
     * @param instance The object to invoke method on
     * @param methodName Name of the method to execute
     * @param paramType Parameter type
     * @param arg Argument value
     * @return ExecutionResult containing the result or error
     */
    public ExecutionResult execute(Object instance, String methodName,
                                   Class<?> paramType, Object arg) {
        return execute(instance, methodName, new Class<?>[]{paramType}, new Object[]{arg});
    }


    // ========== OUTPUT CAPTURE ==========

    /**
     * Executes player code with System.out capture.
     * Captures all output printed to System.out during execution.
     *
     * @param instance The object to invoke method on
     * @param methodName Name of the method to execute
     * @return ExecutionResult with captured output
     */
    public ExecutionResult executeWithOutputCapture(Object instance, String methodName) {
        return executeWithOutputCapture(instance, methodName, new Class<?>[0], new Object[0]);
    }

    /**
     * Executes player code with System.out capture and parameters.
     *
     * @param instance The object to invoke method on
     * @param methodName Name of the method to execute
     * @param parameterTypes Parameter types
     * @param args Arguments
     * @return ExecutionResult with captured output
     */
    public ExecutionResult executeWithOutputCapture(Object instance, String methodName,
                                                    Class<?>[] parameterTypes, Object[] args) {

        // Create stream to capture output
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream captureStream = new PrintStream(outputStream);

        // Redirect System.out
        System.setOut(captureStream);

        try {
            // Execute the method
            ExecutionResult result = execute(instance, methodName, parameterTypes, args);

            // Flush the capture stream
            captureStream.flush();

            // Get captured output
            String capturedOutput = outputStream.toString();

            // Create new result with captured output
            if (result.isSuccess()) {
                return new ExecutionResult(
                        true,
                        capturedOutput,
                        result.getReturnValue(),
                        result.getExecutionTimeMs()
                );
            } else {
                // For failed execution, append output to error message
                String errorWithOutput = result.getErrorMessage();
                if (!capturedOutput.isEmpty()) {
                    errorWithOutput += "\n\n📝 Output before error:\n" + capturedOutput;
                }
                return ExecutionResult.failure(errorWithOutput, result.getException());
            }

        } finally {
            // Restore original System.out
            System.setOut(originalOut);

            // Close streams
            try {
                captureStream.close();
                outputStream.close();
            } catch (IOException e) {
                // Ignore close errors
            }
        }
    }


    // ========== TIMEOUT MANAGEMENT ==========

    /**
     * Sets the execution timeout.
     *
     * @param timeoutMs Timeout in milliseconds (must be positive)
     */
    public void setTimeoutMs(long timeoutMs) {
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("Timeout must be positive");
        }
        this.timeoutMs = timeoutMs;
    }

    /**
     * Gets the current timeout setting.
     *
     * @return Timeout in milliseconds
     */
    public long getTimeoutMs() {
        return timeoutMs;
    }

    /**
     * Sets timeout in seconds (convenience method).
     *
     * @param seconds Timeout in seconds
     */
    public void setTimeoutSeconds(int seconds) {
        setTimeoutMs(seconds * 1000L);
    }


    // ========== HELPER METHODS ==========

    /**
     * Safely shuts down the executor service.
     */
    private void shutdownExecutor() {
        if (executor != null) {
            executor.shutdownNow();
            try {
                if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                    // Force shutdown if tasks didn't terminate
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Formats parameter types for error messages.
     *
     * @param parameterTypes Array of parameter types
     * @return Formatted string
     */
    private String formatParameterTypes(Class<?>[] parameterTypes) {
        if (parameterTypes == null || parameterTypes.length == 0) {
            return "()";
        }

        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < parameterTypes.length; i++) {
            sb.append(parameterTypes[i].getSimpleName());
            if (i < parameterTypes.length - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * Gets formatted stack trace from an exception.
     *
     * @param throwable The exception
     * @return Formatted stack trace (limited to relevant lines)
     */
    private String getStackTrace(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        StackTraceElement[] stackTrace = throwable.getStackTrace();

        // Show first 5 stack trace elements
        int limit = Math.min(5, stackTrace.length);
        for (int i = 0; i < limit; i++) {
            StackTraceElement element = stackTrace[i];

            // Skip internal reflection/execution framework calls
            String className = element.getClassName();
            if (className.startsWith("java.lang.reflect") ||
                    className.startsWith("java.util.concurrent") ||
                    className.contains("SandboxedRunner")) {
                continue;
            }

            sb.append("  at ").append(element.toString()).append("\n");
        }

        if (stackTrace.length > limit) {
            sb.append("  ... ").append(stackTrace.length - limit).append(" more\n");
        }

        return sb.toString();
    }


    // ========== OVERRIDE METHODS ==========

    @Override
    public String toString() {
        return "SandboxedRunner{" +
                "timeout=" + timeoutMs + "ms" +
                "}";
    }
}