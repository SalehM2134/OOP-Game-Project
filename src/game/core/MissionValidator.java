package game.core;

import game.execution.CodeExecutionEngine;
import game.execution.ExecutionResult;

/**
 * Validates player code against mission requirements using the execution engine.
 */
public class MissionValidator {
    private CodeExecutionEngine engine;

    public MissionValidator() {
        this.engine = new CodeExecutionEngine(10000); // 10 second timeout
    }

    /**
     * Validates player code for a specific mission.
     *
     * @param playerCode The code written by the player
     * @param mission The mission to validate against
     * @return ValidationResult with success status and feedback
     */
    public ValidationResult validate(String playerCode, Mission mission) {
        // Step 1: Compile and execute
        ExecutionResult execResult = engine.executePlayerCode(
                playerCode,
                mission.getRequiredMethodName()
        );

        // Step 2: Check if execution succeeded
        if (!execResult.isSuccess()) {
            return new ValidationResult(
                    false,
                    "❌ Your code has errors:\n\n" + execResult.getErrorMessage(),
                    execResult
            );
        }

        // Step 3: Check output matches expected
        String output = execResult.getOutput().trim();
        String expected = mission.getExpectedOutput().trim();

        if (!output.contains(expected)) {
            return new ValidationResult(
                    false,
                    "❌ Output doesn't match!\n\n" +
                            "Expected: " + expected + "\n" +
                            "Got: " + output,
                    execResult
            );
        }

        // Step 4: Validate method signature using reflection
        try {
            Object instance = engine.getCompiledInstance(playerCode);
            java.lang.reflect.Method method = instance.getClass()
                    .getMethod(mission.getRequiredMethodName());

            // Success!
            return new ValidationResult(
                    true,
                    "✅ Mission Complete!\n\n" +
                            "Output: " + output + "\n" +
                            "Execution time: " + execResult.getExecutionTimeMs() + "ms",
                    execResult
            );

        } catch (NoSuchMethodException e) {
            return new ValidationResult(
                    false,
                    "❌ Method '" + mission.getRequiredMethodName() + "()' not found!\n" +
                            "Make sure you defined it correctly.",
                    execResult
            );
        } catch (Exception e) {
            return new ValidationResult(
                    false,
                    "❌ Error checking your code: " + e.getMessage(),
                    execResult
            );
        }
    }

    /**
     * Result of mission validation.
     */
    public static class ValidationResult {
        private boolean success;
        private String feedback;
        private ExecutionResult executionResult;

        public ValidationResult(boolean success, String feedback, ExecutionResult executionResult) {
            this.success = success;
            this.feedback = feedback;
            this.executionResult = executionResult;
        }

        public boolean isSuccess() { return success; }
        public String getFeedback() { return feedback; }
        public ExecutionResult getExecutionResult() { return executionResult; }
    }
}