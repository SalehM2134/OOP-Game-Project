package game.execution;

/**
 * Test class for ExecutionResult.
 * Tests all constructors, methods, and edge cases.
 */
public class ExecutionResultTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING EXECUTIONRESULT TESTS\n");
        System.out.println("=" .repeat(60));

        testSuccessfulResult();
        testFailedResult();
        testStaticFactoryMethods();
        testUtilityMethods();
        testEdgeCases();
        testToString();

        System.out.println("=" .repeat(60));
        System.out.println("\n✅ ALL TESTS COMPLETED!");
    }

    // ========== TEST 1: Successful Result ==========
    public static void testSuccessfulResult() {
        System.out.println("\n📋 TEST 1: Successful Execution Result");
        System.out.println("-".repeat(60));

        ExecutionResult result = new ExecutionResult(
                true,                    // success
                "Hello, World!",         // output
                42,                      // return value
                150                      // execution time
        );

        System.out.println("✓ Created successful result");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Output: " + result.getOutput());
        System.out.println("  - Return Value: " + result.getReturnValue());
        System.out.println("  - Execution Time: " + result.getExecutionTimeMs() + "ms");
        System.out.println("  - Has Error: " + result.hasError());
        System.out.println("  - Has Output: " + result.hasOutput());

        // Verify expectations
        assert result.isSuccess() == true : "Should be successful";
        assert result.getOutput().equals("Hello, World!") : "Output should match";
        assert result.getReturnValue().equals(42) : "Return value should be 42";
        assert result.getExecutionTimeMs() == 150 : "Execution time should be 150ms";

        System.out.println("✅ Test 1 PASSED\n");
    }

    // ========== TEST 2: Failed Result ==========
    public static void testFailedResult() {
        System.out.println("\n📋 TEST 2: Failed Execution Result");
        System.out.println("-".repeat(60));

        Exception testException = new RuntimeException("Division by zero");
        ExecutionResult result = new ExecutionResult(
                false,                           // success
                "Runtime error occurred",        // error message
                testException                    // exception
        );

        System.out.println("✓ Created failed result");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Error Message: " + result.getErrorMessage());
        System.out.println("  - Has Error: " + result.hasError());
        System.out.println("  - Exception: " + result.getException().getMessage());

        // Verify expectations
        assert result.isSuccess() == false : "Should be unsuccessful";
        assert result.hasError() == true : "Should have error";
        assert result.getErrorMessage().contains("Runtime error") : "Error message should match";

        System.out.println("✅ Test 2 PASSED\n");
    }

    // ========== TEST 3: Static Factory Methods ==========
    public static void testStaticFactoryMethods() {
        System.out.println("\n📋 TEST 3: Static Factory Methods");
        System.out.println("-".repeat(60));

        // Test success()
        ExecutionResult success1 = ExecutionResult.success();
        System.out.println("✓ ExecutionResult.success()");
        System.out.println("  - Success: " + success1.isSuccess());
        assert success1.isSuccess() == true;

        // Test success(output)
        ExecutionResult success2 = ExecutionResult.success("Output text");
        System.out.println("✓ ExecutionResult.success(output)");
        System.out.println("  - Output: " + success2.getOutput());
        assert success2.getOutput().equals("Output text");

        // Test success(output, time)
        ExecutionResult success3 = ExecutionResult.success("Output", 100);
        System.out.println("✓ ExecutionResult.success(output, time)");
        System.out.println("  - Execution Time: " + success3.getExecutionTimeMs() + "ms");
        assert success3.getExecutionTimeMs() == 100;

        // Test failure(message)
        ExecutionResult failure1 = ExecutionResult.failure("Error occurred");
        System.out.println("✓ ExecutionResult.failure(message)");
        System.out.println("  - Error: " + failure1.getErrorMessage());
        assert failure1.isSuccess() == false;

        // Test failure(message, exception)
        ExecutionResult failure2 = ExecutionResult.failure("Error", new Exception("Test"));
        System.out.println("✓ ExecutionResult.failure(message, exception)");
        System.out.println("  - Exception: " + failure2.getException().getMessage());
        assert failure2.getException() != null;

        System.out.println("✅ Test 3 PASSED\n");
    }

    // ========== TEST 4: Utility Methods ==========
    public static void testUtilityMethods() {
        System.out.println("\n📋 TEST 4: Utility Methods");
        System.out.println("-".repeat(60));

        // Test hasOutput()
        ExecutionResult withOutput = ExecutionResult.success("Some output");
        System.out.println("✓ Result with output");
        System.out.println("  - Has output: " + withOutput.hasOutput());
        assert withOutput.hasOutput() == true;

        ExecutionResult noOutput = ExecutionResult.success();
        System.out.println("✓ Result without output");
        System.out.println("  - Has output: " + noOutput.hasOutput());
        assert noOutput.hasOutput() == false;

        // Test hasError()
        ExecutionResult withError = ExecutionResult.failure("Error message");
        System.out.println("✓ Result with error");
        System.out.println("  - Has error: " + withError.hasError());
        assert withError.hasError() == true;

        // Test getDetailedError()
        Exception ex = new RuntimeException("Test exception");
        ExecutionResult withException = ExecutionResult.failure("Error", ex);
        String detailedError = withException.getDetailedError();
        System.out.println("✓ Detailed error:");
        System.out.println("  " + detailedError.substring(0, Math.min(50, detailedError.length())) + "...");
        assert detailedError.contains("Test exception");

        System.out.println("✅ Test 4 PASSED\n");
    }

    // ========== TEST 5: Edge Cases ==========
    public static void testEdgeCases() {
        System.out.println("\n📋 TEST 5: Edge Cases");
        System.out.println("-".repeat(60));

        // Test null output
        ExecutionResult nullOutput = new ExecutionResult(true, null, null, 0);
        System.out.println("✓ Null output handled");
        System.out.println("  - Output: '" + nullOutput.getOutput() + "'");
        assert nullOutput.getOutput().equals("");

        // Test null error message
        ExecutionResult nullError = new ExecutionResult(false, null, null);
        System.out.println("✓ Null error message handled");
        System.out.println("  - Error: '" + nullError.getErrorMessage() + "'");
        assert nullError.getErrorMessage().equals("Unknown error");

        // Test very long output
        String longOutput = "X".repeat(1000);
        ExecutionResult longResult = ExecutionResult.success(longOutput);
        System.out.println("✓ Long output handled");
        System.out.println("  - Output length: " + longResult.getOutput().length());
        assert longResult.getOutput().length() == 1000;

        // Test zero execution time
        ExecutionResult zeroTime = new ExecutionResult(true, "", null, 0);
        System.out.println("✓ Zero execution time handled");
        System.out.println("  - Execution time: " + zeroTime.getExecutionTimeMs() + "ms");
        assert zeroTime.getExecutionTimeMs() == 0;

        System.out.println("✅ Test 5 PASSED\n");
    }

    // ========== TEST 6: toString() and Display Methods ==========
    public static void testToString() {
        System.out.println("\n📋 TEST 6: toString() and Display Methods");
        System.out.println("-".repeat(60));

        // Test successful toString()
        ExecutionResult success = new ExecutionResult(true, "Output", 42, 100);
        System.out.println("✓ Successful result toString():");
        System.out.println("  " + success.toString());

        // Test failed toString()
        ExecutionResult failure = ExecutionResult.failure("Compilation error");
        System.out.println("✓ Failed result toString():");
        System.out.println("  " + failure.toString());

        // Test toDisplayMessage() for success
        System.out.println("✓ Display message (success):");
        String successDisplay = success.toDisplayMessage();
        System.out.println("  " + successDisplay.replace("\n", "\n  "));
        assert successDisplay.contains("✅");

        // Test toDisplayMessage() for failure
        System.out.println("✓ Display message (failure):");
        String failureDisplay = failure.toDisplayMessage();
        System.out.println("  " + failureDisplay.replace("\n", "\n  "));
        assert failureDisplay.contains("❌");

        System.out.println("✅ Test 6 PASSED\n");
    }
}