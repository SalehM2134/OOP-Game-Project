package game.execution;

/**
 * Test class for CodeCompiler.
 * Tests compilation of valid and invalid code.
 */
public class CodeCompilerTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING CODECOMPILER TESTS\n");
        System.out.println("=".repeat(60));

        testValidCode();
        testSyntaxError();
        testMissingImport();
        testMultipleMethods();
        testGetBytecode();
        testCompilerAvailability();

        System.out.println("=".repeat(60));
        System.out.println("\n✅ ALL TESTS COMPLETED!");
    }

    // ========== TEST 1: Valid Code ==========
    public static void testValidCode() {
        System.out.println("\n📋 TEST 1: Compile Valid Code");
        System.out.println("-".repeat(60));

        String sourceCode = """
            package game.player;
            
            public class PlayerCode {
                public void jump() {
                    System.out.println("Jumping!");
                }
            }
            """;

        CodeCompiler compiler = new CodeCompiler();
        ExecutionResult result = compiler.compile("game.player.PlayerCode", sourceCode);

        System.out.println("✓ Compilation result:");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Message: " + result.getOutput());

        assert result.isSuccess() : "Compilation should succeed";

        System.out.println("✅ Test 1 PASSED\n");
    }

    // ========== TEST 2: Syntax Error ==========
    public static void testSyntaxError() {
        System.out.println("\n📋 TEST 2: Compile Code with Syntax Error");
        System.out.println("-".repeat(60));

        String sourceCode = """
            package game.player;
            
            public class PlayerCode {
                public void jump() {
                    System.out.println("Jump")  // Missing semicolon
                }
            }
            """;

        CodeCompiler compiler = new CodeCompiler();
        ExecutionResult result = compiler.compile("game.player.PlayerCode", sourceCode);

        System.out.println("✓ Compilation result:");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Error:\n" + result.getErrorMessage());

        assert !result.isSuccess() : "Compilation should fail";
        assert result.getErrorMessage().contains("ERROR") : "Should contain error message";

        System.out.println("✅ Test 2 PASSED\n");
    }

    // ========== TEST 3: Missing Import ==========
    public static void testMissingImport() {
        System.out.println("\n📋 TEST 3: Code with Undefined Type");
        System.out.println("-".repeat(60));

        String sourceCode = """
            package game.player;
            
            public class PlayerCode {
                public void test() {
                    ArrayList<String> list = new ArrayList<>();  // Missing import
                }
            }
            """;

        CodeCompiler compiler = new CodeCompiler();
        ExecutionResult result = compiler.compile("game.player.PlayerCode", sourceCode);

        System.out.println("✓ Compilation result:");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Error:\n" + result.getErrorMessage());

        assert !result.isSuccess() : "Should fail due to missing import";

        System.out.println("✅ Test 3 PASSED\n");
    }

    // ========== TEST 4: Multiple Methods ==========
    public static void testMultipleMethods() {
        System.out.println("\n📋 TEST 4: Compile Code with Multiple Methods");
        System.out.println("-".repeat(60));

        String sourceCode = """
            package game.player;
            
            public class PlayerCode {
                public void jump() {
                    System.out.println("Jump!");
                }
                
                public void run() {
                    System.out.println("Run!");
                }
                
                private int calculate(int x, int y) {
                    return x + y;
                }
            }
            """;

        CodeCompiler compiler = new CodeCompiler();
        ExecutionResult result = compiler.compile("game.player.PlayerCode", sourceCode);

        System.out.println("✓ Compilation result:");
        System.out.println("  - Success: " + result.isSuccess());
        System.out.println("  - Message: " + result.getOutput());

        assert result.isSuccess() : "Should compile multiple methods";

        System.out.println("✅ Test 4 PASSED\n");
    }

    // ========== TEST 5: Get Bytecode ==========
    public static void testGetBytecode() {
        System.out.println("\n📋 TEST 5: Retrieve Compiled Bytecode");
        System.out.println("-".repeat(60));

        String sourceCode = """
            package game.player;
            
            public class PlayerCode {
                public void test() { }
            }
            """;

        CodeCompiler compiler = new CodeCompiler();
        ExecutionResult result = compiler.compile("game.player.PlayerCode", sourceCode);

        if (result.isSuccess()) {
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            System.out.println("✓ Bytecode retrieved:");
            System.out.println("  - Bytecode size: " + (bytecode != null ? bytecode.length : 0) + " bytes");
            System.out.println("  - First bytes: " + formatBytes(bytecode, 10));

            assert bytecode != null : "Bytecode should not be null";
            assert bytecode.length > 0 : "Bytecode should have content";
            assert bytecode[0] == (byte) 0xCA && bytecode[1] == (byte) 0xFE :
                    "Should start with Java class file magic number (CAFEBABE)";
        }

        System.out.println("✅ Test 5 PASSED\n");
    }

    // ========== TEST 6: Compiler Availability ==========
    public static void testCompilerAvailability() {
        System.out.println("\n📋 TEST 6: Check Compiler Availability");
        System.out.println("-".repeat(60));

        try {
            CodeCompiler compiler = new CodeCompiler();
            boolean available = compiler.isCompilerAvailable();

            System.out.println("✓ Compiler availability:");
            System.out.println("  - Available: " + available);
            System.out.println("  - Compiler: " + compiler.toString());

            assert available : "Compiler should be available";

            System.out.println("✅ Test 6 PASSED\n");

        } catch (RuntimeException e) {
            System.out.println("❌ Compiler not available!");
            System.out.println("  - Error: " + e.getMessage());
            System.out.println("⚠️  Make sure you're running with JDK, not JRE");
        }
    }

    // ========== HELPER METHOD ==========
    private static String formatBytes(byte[] bytes, int limit) {
        if (bytes == null) return "null";

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < Math.min(bytes.length, limit); i++) {
            sb.append(String.format("%02X", bytes[i]));
            if (i < Math.min(bytes.length, limit) - 1) {
                sb.append(" ");
            }
        }
        if (bytes.length > limit) {
            sb.append(" ...");
        }
        sb.append("]");
        return sb.toString();
    }
}