package game.execution;

/**
 * Represents the result of code compilation and execution.
 *
 * This class stores:
 * - Success/failure status
 * - Output produced by the code
 * - Error messages (compilation or runtime)
 * - Return value from the executed method
 * - Execution time in milliseconds
 * - Exception details if any error occurred
 *
 * Used by: CodeCompiler, SandboxedRunner, CodeExecutionEngine
 *
 * @author Your Team Name
 * @version 1.0
 */
public class ExecutionResult {

    // ========== FIELDS ==========

    /**
     * Indicates whether compilation/execution was successful
     */
    private boolean success;

    /**
     * Output captured from System.out during execution
     */
    private String output;

    /**
     * Error message describing what went wrong (if success = false)
     */
    private String errorMessage;

    /**
     * The return value from the executed method (if any)
     */
    private Object returnValue;

    /**
     * Time taken to execute the code in milliseconds
     */
    private long executionTimeMs;

    /**
     * The exception that occurred (if any)
     */
    private Exception exception;


    // ========== CONSTRUCTORS ==========

    /**
     * Constructor for SUCCESSFUL execution.
     *
     * @param success Should be true
     * @param output The output printed during execution
     * @param returnValue The value returned by the method
     * @param executionTimeMs Time taken in milliseconds
     */
    public ExecutionResult(boolean success, String output, Object returnValue, long executionTimeMs) {
        this.success = success;
        this.output = output != null ? output : "";
        this.returnValue = returnValue;
        this.executionTimeMs = executionTimeMs;
        this.errorMessage = null;
        this.exception = null;
    }

    /**
     * Constructor for FAILED execution.
     *
     * @param success Should be false
     * @param errorMessage Description of the error
     * @param exception The exception that was thrown
     */
    public ExecutionResult(boolean success, String errorMessage, Exception exception) {
        this.success = success;
        this.errorMessage = errorMessage != null ? errorMessage : "Unknown error";
        this.exception = exception;
        this.output = "";
        this.returnValue = null;
        this.executionTimeMs = 0;
    }

    /**
     * Constructor for FAILED execution without exception.
     *
     * @param success Should be false
     * @param errorMessage Description of the error
     */
    public ExecutionResult(boolean success, String errorMessage) {
        this(success, errorMessage, null);
    }


    // ========== GETTERS ==========

    /**
     * @return true if compilation/execution succeeded, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * @return The output captured from System.out
     */
    public String getOutput() {
        return output;
    }

    /**
     * @return Error message if execution failed, null if successful
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * @return The return value from the executed method
     */
    public Object getReturnValue() {
        return returnValue;
    }

    /**
     * @return Execution time in milliseconds
     */
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    /**
     * @return The exception that occurred, or null if none
     */
    public Exception getException() {
        return exception;
    }


    // ========== SETTERS ==========

    /**
     * Sets the success status.
     * @param success true for success, false for failure
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Sets the output text.
     * @param output The output to set
     */
    public void setOutput(String output) {
        this.output = output;
    }

    /**
     * Sets the error message.
     * @param errorMessage The error message to set
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Sets the return value.
     * @param returnValue The return value to set
     */
    public void setReturnValue(Object returnValue) {
        this.returnValue = returnValue;
    }

    /**
     * Sets the execution time.
     * @param executionTimeMs Execution time in milliseconds
     */
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    /**
     * Sets the exception.
     * @param exception The exception to set
     */
    public void setException(Exception exception) {
        this.exception = exception;
    }


    // ========== UTILITY METHODS ==========

    /**
     * Checks if there is an error message.
     * @return true if error message exists
     */
    public boolean hasError() {
        return errorMessage != null && !errorMessage.isEmpty();
    }

    /**
     * Checks if there is output.
     * @return true if output exists
     */
    public boolean hasOutput() {
        return output != null && !output.isEmpty();
    }

    /**
     * Gets a detailed error description including exception stack trace.
     * @return Detailed error information
     */
    public String getDetailedError() {
        StringBuilder sb = new StringBuilder();

        if (errorMessage != null) {
            sb.append(errorMessage);
        }

        if (exception != null) {
            sb.append("\n\nException: ").append(exception.getClass().getSimpleName());
            sb.append("\nMessage: ").append(exception.getMessage());

            // Add first few stack trace elements
            StackTraceElement[] stackTrace = exception.getStackTrace();
            if (stackTrace.length > 0) {
                sb.append("\n\nStack Trace:\n");
                int limit = Math.min(5, stackTrace.length);
                for (int i = 0; i < limit; i++) {
                    sb.append("  at ").append(stackTrace[i].toString()).append("\n");
                }
                if (stackTrace.length > 5) {
                    sb.append("  ... ").append(stackTrace.length - 5).append(" more\n");
                }
            }
        }

        return sb.toString();
    }


    // ========== OVERRIDDEN METHODS ==========

    /**
     * Returns a string representation of this execution result.
     * Useful for debugging and logging.
     */
    @Override
    public String toString() {
        if (success) {
            return String.format("ExecutionResult{success=true, output='%s', executionTime=%dms, returnValue=%s}",
                    output, executionTimeMs, returnValue);
        } else {
            return String.format("ExecutionResult{success=false, error='%s'}",
                    errorMessage);
        }
    }

    /**
     * Creates a formatted display message for UI.
     * @return User-friendly message
     */
    public String toDisplayMessage() {
        if (success) {
            StringBuilder sb = new StringBuilder();
            sb.append("✅ Success!\n\n");

            if (hasOutput()) {
                sb.append("Output:\n").append(output).append("\n\n");
            }

            if (returnValue != null) {
                sb.append("Returned: ").append(returnValue).append("\n");
            }

            sb.append("Execution time: ").append(executionTimeMs).append("ms");

            return sb.toString();
        } else {
            return "❌ Error:\n\n" + errorMessage;
        }
    }


    // ========== STATIC FACTORY METHODS ==========

    /**
     * Creates a successful result with no output.
     * @return ExecutionResult indicating success
     */
    public static ExecutionResult success() {
        return new ExecutionResult(true, "", null, 0);
    }

    /**
     * Creates a successful result with output.
     * @param output The output produced
     * @return ExecutionResult indicating success
     */
    public static ExecutionResult success(String output) {
        return new ExecutionResult(true, output, null, 0);
    }

    /**
     * Creates a successful result with output and execution time.
     * @param output The output produced
     * @param executionTimeMs Execution time in milliseconds
     * @return ExecutionResult indicating success
     */
    public static ExecutionResult success(String output, long executionTimeMs) {
        return new ExecutionResult(true, output, null, executionTimeMs);
    }

    /**
     * Creates a failed result with error message.
     * @param errorMessage The error description
     * @return ExecutionResult indicating failure
     */
    public static ExecutionResult failure(String errorMessage) {
        return new ExecutionResult(false, errorMessage, null);
    }

    /**
     * Creates a failed result with error message and exception.
     * @param errorMessage The error description
     * @param exception The exception that occurred
     * @return ExecutionResult indicating failure
     */
    public static ExecutionResult failure(String errorMessage, Exception exception) {
        return new ExecutionResult(false, errorMessage, exception);
    }
}