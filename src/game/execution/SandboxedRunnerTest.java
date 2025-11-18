package game.execution;

/**
 * Test class for SandboxedRunner.
 * Tests execution, timeout, output capture, and error handling.
 */
public class SandboxedRunnerTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING SANDBOXEDRUNNER TESTS\n");
        System.out.println("=".repeat(60));

        testBasicExecution();
        testWithOutput();
        testWithReturnValue();
        testTimeout();
        testRuntimeError();
        testWithParameters();

        System.out.println("=".repeat(60));
        System.out.println("\n✅ ALL TESTS COMPLETED!");
    }

    // ========== TEST 1: Basic Execution ==========
    public static void testBasicExecution() {
        System.out.println("\n📋 TEST 1: Basic Execution");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public void jump() {
                        // Simple method
                    }
                }
                """;

            // Compile and load
            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            // Execute
            SandboxedRunner runner = new SandboxedRunner();
            ExecutionResult result = runner.execute(instance, "jump");

            System.out.println("✓ Execution result:");
            System.out.println("  - Success: " + result.isSuccess());
            System.out.println("  - Execution time: " + result.getExecutionTimeMs() + "ms");

            assert result.isSuccess() : "Execution should succeed";

            System.out.println("✅ Test 1 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 1 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 2: With Output ==========
    public static void testWithOutput() {
        System.out.println("\n📋 TEST 2: Execution with Output Capture");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public void jump() {
                        System.out.println("Player is jumping!");
                        System.out.println("Jump height: 10");
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            // Execute with output capture
            SandboxedRunner runner = new SandboxedRunner();
            ExecutionResult result = runner.executeWithOutputCapture(instance, "jump");

            System.out.println("✓ Execution with output:");
            System.out.println("  - Success: " + result.isSuccess());
            System.out.println("  - Captured output:");
            System.out.println("    " + result.getOutput().replace("\n", "\n    "));

            assert result.isSuccess();
            assert result.getOutput().contains("Player is jumping!");
            assert result.getOutput().contains("Jump height: 10");

            System.out.println("✅ Test 2 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 2 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 3: With Return Value ==========
    public static void testWithReturnValue() {
        System.out.println("\n📋 TEST 3: Execution with Return Value");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public int calculate() {
                        return 42;
                    }
                    
                    public String getMessage() {
                        return "Hello from player code!";
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            SandboxedRunner runner = new SandboxedRunner();

            // Test int return
            ExecutionResult result1 = runner.execute(instance, "calculate");
            System.out.println("✓ calculate() returned:");
            System.out.println("  - Value: " + result1.getReturnValue());
            System.out.println("  - Type: " + result1.getReturnValue().getClass().getSimpleName());

            assert result1.getReturnValue().equals(42);

            // Test String return
            ExecutionResult result2 = runner.execute(instance, "getMessage");
            System.out.println("✓ getMessage() returned:");
            System.out.println("  - Value: " + result2.getReturnValue());

            assert result2.getReturnValue().equals("Hello from player code!");

            System.out.println("✅ Test 3 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 3 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 4: Timeout ==========
    public static void testTimeout() {
        System.out.println("\n📋 TEST 4: Execution Timeout");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public void infiniteLoop() {
                        while (true) {
                            // Infinite loop
                        }
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            // Execute with short timeout
            SandboxedRunner runner = new SandboxedRunner(2000); // 2 seconds
            System.out.println("⏱️  Executing infinite loop with 2 second timeout...");

            long startTime = System.currentTimeMillis();
            ExecutionResult result = runner.execute(instance, "infiniteLoop");
            long duration = System.currentTimeMillis() - startTime;

            System.out.println("✓ Timeout handled:");
            System.out.println("  - Success: " + result.isSuccess());
            System.out.println("  - Duration: " + duration + "ms");
            System.out.println("  - Error: " + result.getErrorMessage().substring(0, 50) + "...");

            assert !result.isSuccess() : "Should fail due to timeout";
            assert result.getErrorMessage().contains("timeout") ||
                    result.getErrorMessage().contains("Timeout");
            assert duration >= 2000 && duration < 3000 : "Should timeout around 2 seconds";

            System.out.println("✅ Test 4 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 4 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 5: Runtime Error ==========
    public static void testRuntimeError() {
        System.out.println("\n📋 TEST 5: Runtime Error Handling");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public void divideByZero() {
                        int x = 10 / 0;  // ArithmeticException
                    }
                    
                    public void nullPointer() {
                        String s = null;
                        s.length();  // NullPointerException
                    }
                    
                    public void arrayIndexOut() {
                        int[] arr = new int[5];
                        int x = arr[10];  // ArrayIndexOutOfBoundsException
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            SandboxedRunner runner = new SandboxedRunner();

            // Test division by zero
            System.out.println("✓ Testing division by zero:");
            ExecutionResult result1 = runner.execute(instance, "divideByZero");
            System.out.println("  - Success: " + result1.isSuccess());
            System.out.println("  - Error contains 'by zero': " +
                    result1.getErrorMessage().toLowerCase().contains("by zero"));

            assert !result1.isSuccess();

            // Test null pointer
            System.out.println("✓ Testing null pointer:");
            ExecutionResult result2 = runner.execute(instance, "nullPointer");
            System.out.println("  - Success: " + result2.isSuccess());
            System.out.println("  - Error type: NullPointerException");

            assert !result2.isSuccess();

            // Test array index out of bounds
            System.out.println("✓ Testing array index out of bounds:");
            ExecutionResult result3 = runner.execute(instance, "arrayIndexOut");
            System.out.println("  - Success: " + result3.isSuccess());
            System.out.println("  - Error type: ArrayIndexOutOfBoundsException");

            assert !result3.isSuccess();

            System.out.println("✅ Test 5 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 5 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 6: With Parameters ==========
    public static void testWithParameters() {
        System.out.println("\n📋 TEST 6: Execution with Parameters");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public int add(int a, int b) {
                        return a + b;
                    }
                    
                    public String greet(String name) {
                        return "Hello, " + name + "!";
                    }
                    
                    public double multiply(double x, double y) {
                        return x * y;
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            Object instance = loader.createInstance(clazz);

            SandboxedRunner runner = new SandboxedRunner();

            // Test add(int, int)
            ExecutionResult result1 = runner.execute(
                    instance,
                    "add",
                    new Class<?>[]{int.class, int.class},
                    new Object[]{5, 3}
            );
            System.out.println("✓ add(5, 3) returned:");
            System.out.println("  - Value: " + result1.getReturnValue());
            assert result1.getReturnValue().equals(8);

            // Test greet(String)
            ExecutionResult result2 = runner.execute(
                    instance,
                    "greet",
                    String.class,
                    "Player"
            );
            System.out.println("✓ greet(\"Player\") returned:");
            System.out.println("  - Value: " + result2.getReturnValue());
            assert result2.getReturnValue().equals("Hello, Player!");

            // Test multiply(double, double)
            ExecutionResult result3 = runner.execute(
                    instance,
                    "multiply",
                    new Class<?>[]{double.class, double.class},
                    new Object[]{2.5, 4.0}
            );
            System.out.println("✓ multiply(2.5, 4.0) returned:");
            System.out.println("  - Value: " + result3.getReturnValue());
            assert result3.getReturnValue().equals(10.0);

            System.out.println("✅ Test 6 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 6 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}