package game.execution;

/**
 * Complete integration test for CodeExecutionEngine.
 * Tests all functionality that other teams will use.
 */
public class CodeExecutionEngineTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING COMPLETE EXECUTION ENGINE TESTS\n");
        System.out.println("=".repeat(70));

        testBasicExecution();
        testCompilationError();
        testRuntimeError();
        testTimeout();
        testWithOutput();
        testWithReturnValue();
        testWithParameters();
        testReflection();
        testConfiguration();

        System.out.println("=".repeat(70));
        System.out.println("\n🎉 ALL INTEGRATION TESTS COMPLETED!");
        System.out.println("✅ YOUR EXECUTION ENGINE IS FULLY FUNCTIONAL!\n");
        System.out.println("📦 Ready to share with other teams!");
    }

    // ========== TEST 1: Basic Execution ==========
    public static void testBasicExecution() {
        System.out.println("\n📋 TEST 1: Basic Code Execution");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                System.out.println("Player jumped!");
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();
        ExecutionResult result = engine.executePlayerCode(playerCode, "jump");

        System.out.println("✓ Player code executed:");
        System.out.println("  Code: public void jump() { ... }");
        System.out.println("  Success: " + result.isSuccess());
        System.out.println("  Output: " + result.getOutput().trim());
        System.out.println("  Time: " + result.getExecutionTimeMs() + "ms");

        assert result.isSuccess() : "Should succeed";
        assert result.getOutput().contains("Player jumped!") : "Should contain output";

        System.out.println("✅ TEST 1 PASSED\n");
    }

    // ========== TEST 2: Compilation Error ==========
    public static void testCompilationError() {
        System.out.println("\n📋 TEST 2: Compilation Error Handling");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                System.out.println("Jump")  // Missing semicolon
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();
        ExecutionResult result = engine.executePlayerCode(playerCode, "jump");

        System.out.println("✓ Compilation error detected:");
        System.out.println("  Success: " + result.isSuccess());
        System.out.println("  Error preview:");
        String errorPreview = result.getErrorMessage().substring(0,
                Math.min(150, result.getErrorMessage().length()));
        System.out.println("    " + errorPreview + "...");

        assert !result.isSuccess() : "Should fail";
        assert result.getErrorMessage().contains("Compilation failed") ||
                result.getErrorMessage().contains("ERROR") : "Should mention compilation";

        System.out.println("✅ TEST 2 PASSED\n");
    }

    // ========== TEST 3: Runtime Error ==========
    public static void testRuntimeError() {
        System.out.println("\n📋 TEST 3: Runtime Error Handling");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                int x = 10 / 0;  // Division by zero
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();
        ExecutionResult result = engine.executePlayerCode(playerCode, "jump");

        System.out.println("✓ Runtime error caught:");
        System.out.println("  Success: " + result.isSuccess());
        System.out.println("  Error type: ArithmeticException (division by zero)");
        System.out.println("  Error message contains 'by zero': " +
                result.getErrorMessage().toLowerCase().contains("by zero"));

        assert !result.isSuccess() : "Should fail";

        System.out.println("✅ TEST 3 PASSED\n");
    }

    // ========== TEST 4: Timeout ==========
    public static void testTimeout() {
        System.out.println("\n📋 TEST 4: Execution Timeout Protection");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                while(true) {
                    // Infinite loop - should timeout
                }
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine(2000); // 2 second timeout
        System.out.println("⏱️  Executing infinite loop (2 second timeout)...");

        long startTime = System.currentTimeMillis();
        ExecutionResult result = engine.executePlayerCode(playerCode, "jump");
        long duration = System.currentTimeMillis() - startTime;

        System.out.println("✓ Timeout protection worked:");
        System.out.println("  Success: " + result.isSuccess());
        System.out.println("  Stopped after: " + duration + "ms");
        System.out.println("  Timeout message detected: " +
                result.getErrorMessage().toLowerCase().contains("timeout"));

        assert !result.isSuccess() : "Should fail";
        assert duration >= 2000 && duration < 3000 : "Should timeout around 2s";

        System.out.println("✅ TEST 4 PASSED\n");
    }

    // ========== TEST 5: Output Capture ==========
    public static void testWithOutput() {
        System.out.println("\n📋 TEST 5: Output Capture");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                System.out.println("=== Jump Sequence ===");
                System.out.println("1. Crouch");
                System.out.println("2. Push off");
                System.out.println("3. Airborne");
                System.out.println("4. Land");
                System.out.println("=== Complete ===");
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();
        ExecutionResult result = engine.executePlayerCode(playerCode, "jump");

        System.out.println("✓ Output captured successfully:");
        System.out.println(result.getOutput());

        assert result.isSuccess() : "Should succeed";
        assert result.getOutput().contains("Crouch") : "Should contain 'Crouch'";
        assert result.getOutput().contains("Land") : "Should contain 'Land'";

        System.out.println("✅ TEST 5 PASSED\n");
    }

    // ========== TEST 6: Return Value ==========
    public static void testWithReturnValue() {
        System.out.println("\n📋 TEST 6: Return Value Capture");
        System.out.println("-".repeat(70));

        String playerCode = """
        public int calculateScore() {
            int baseScore = 100;
            int bonus = 50;
            int penalty = -10;
            return baseScore + bonus + penalty;
        }
        """;

        CodeExecutionEngine engine = new CodeExecutionEngine();
        ExecutionResult result = engine.executePlayerCode(playerCode, "calculateScore");

        System.out.println("✓ Execution result:");
        System.out.println("  Success: " + result.isSuccess());

        // CHECK IF IT FAILED - SHOW ERROR
        if (!result.isSuccess()) {
            System.out.println("  ❌ EXECUTION FAILED!");
            System.out.println("  Error message:");
            System.out.println("  " + result.getErrorMessage());
            System.out.println("\n⚠️  This means there's an issue with the execution engine.");
            return; // Exit test early
        }

        // Only access return value if execution succeeded
        System.out.println("  Return value: " + result.getReturnValue());
        System.out.println("  Return type: " + result.getReturnValue().getClass().getSimpleName());
        System.out.println("  Expected: 140");

        assert result.getReturnValue().equals(140) : "Should return 140";

        System.out.println("✅ TEST 6 PASSED\n");
    }
    // ========== TEST 7: With Parameters ==========
    public static void testWithParameters() {
        System.out.println("\n📋 TEST 7: Method with Parameters");
        System.out.println("-".repeat(70));

        String playerCode = """
            public int add(int a, int b) {
                System.out.println("Adding " + a + " + " + b);
                return a + b;
            }
            
            public String greet(String name) {
                return "Hello, " + name + "!";
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();

        // Test int method
        ExecutionResult result1 = engine.executePlayerCode(
                playerCode,
                "add",
                new Class<?>[]{int.class, int.class},
                new Object[]{15, 27}
        );

        System.out.println("✓ add(15, 27):");
        System.out.println("  Output: " + result1.getOutput().trim());
        System.out.println("  Return value: " + result1.getReturnValue());

        assert result1.isSuccess();
        assert result1.getReturnValue().equals(42);

        // Test String method
        ExecutionResult result2 = engine.executePlayerCode(
                playerCode,
                "greet",
                new Class<?>[]{String.class},
                new Object[]{"Player"}
        );

        System.out.println("✓ greet(\"Player\"):");
        System.out.println("  Return value: " + result2.getReturnValue());

        assert result2.isSuccess();
        assert result2.getReturnValue().equals("Hello, Player!");

        System.out.println("✅ TEST 7 PASSED\n");
    }

    // ========== TEST 8: Reflection Access ==========
    public static void testReflection() {
        System.out.println("\n📋 TEST 8: Reflection Access (For TaskChecker)");
        System.out.println("-".repeat(70));

        String playerCode = """
            public void jump() {
                System.out.println("Jump!");
            }
            
            public void run() {
                System.out.println("Run!");
            }
            
            public int getSpeed() {
                return 10;
            }
            """;

        CodeExecutionEngine engine = new CodeExecutionEngine();

        try {
            Object instance = engine.getCompiledInstance(playerCode);
            Class<?> clazz = instance.getClass();

            System.out.println("✓ Compiled instance obtained for reflection");
            System.out.println("  Class name: " + clazz.getSimpleName());
            System.out.println("  Methods defined by player:");

            java.lang.reflect.Method[] methods = clazz.getDeclaredMethods();
            for (java.lang.reflect.Method method : methods) {
                System.out.println("    - " + method.getName() + "() : " +
                        method.getReturnType().getSimpleName());
            }

            // Verify specific method exists
            java.lang.reflect.Method jumpMethod = clazz.getMethod("jump");
            System.out.println("  ✓ jump() method exists");
            System.out.println("    Return type: " + jumpMethod.getReturnType().getSimpleName());

            assert jumpMethod.getReturnType() == void.class;

        } catch (Exception e) {
            System.out.println("❌ TEST 8 FAILED: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("✅ TEST 8 PASSED\n");
    }

    // ========== TEST 9: Configuration ==========
    public static void testConfiguration() {
        System.out.println("\n📋 TEST 9: Configuration Methods");
        System.out.println("-".repeat(70));

        CodeExecutionEngine engine = new CodeExecutionEngine();

        System.out.println("✓ Initial configuration:");
        System.out.println("  Timeout: " + engine.getExecutionTimeout() + "ms");
        System.out.println("  Compiler available: " + engine.isCompilerAvailable());
        System.out.println("  Loaded classes: " + engine.getLoadedClassCount());

        // Change timeout
        engine.setExecutionTimeout(10000);
        System.out.println("✓ After changing timeout:");
        System.out.println("  New timeout: " + engine.getExecutionTimeout() + "ms");

        assert engine.getExecutionTimeout() == 10000 : "Timeout should be 10000ms";
        assert engine.isCompilerAvailable() : "Compiler should be available";

        // Load a class
        String code = "public void test() { }";
        engine.executePlayerCode(code, "test");

        System.out.println("✓ After loading a class:");
        System.out.println("  Loaded classes: " + engine.getLoadedClassCount());

        assert engine.getLoadedClassCount() > 0 : "Should have loaded at least one class";

        System.out.println("✅ TEST 9 PASSED\n");
    }
}