package game.execution;

/**
 * Test class for CodeTemplate.
 * Tests code generation, indentation, and various configurations.
 */
public class CodeTemplateTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING CODETEMPLATE TESTS\n");
        System.out.println("=".repeat(60));

        testBasicCodeGeneration();
        testWithBaseClass();
        testWithoutBaseClass();
        testMultilineCode();
        testStaticWrapMethod();
        testGetters();
        testEmptyCode();

        System.out.println("=".repeat(60));
        System.out.println("\n✅ ALL TESTS COMPLETED!");
    }

    // ========== TEST 1: Basic Code Generation ==========
    public static void testBasicCodeGeneration() {
        System.out.println("\n📋 TEST 1: Basic Code Generation");
        System.out.println("-".repeat(60));

        String playerCode = "public void jump() {\n    System.out.println(\"Jump!\");\n}";
        CodeTemplate template = new CodeTemplate(playerCode);
        String sourceCode = template.generateSourceCode();

        System.out.println("✓ Generated source code:");
        System.out.println(sourceCode);

        // Verify key elements
        assert sourceCode.contains("package game.player;") : "Should have package declaration";
        assert sourceCode.contains("public class PlayerCode") : "Should have class declaration";
        assert sourceCode.contains("public void jump()") : "Should contain player code";

        System.out.println("✅ Test 1 PASSED\n");
    }

    // ========== TEST 2: With Base Class ==========
    public static void testWithBaseClass() {
        System.out.println("\n📋 TEST 2: Code with Base Class");
        System.out.println("-".repeat(60));

        String playerCode = "public void jump() { moveLeft(); }";
        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        String sourceCode = template.generateSourceCode();

        System.out.println("✓ Generated source code with base class:");
        System.out.println(sourceCode);

        assert sourceCode.contains("extends PlayerActions") : "Should extend PlayerActions";

        System.out.println("✅ Test 2 PASSED\n");
    }

    // ========== TEST 3: Without Base Class ==========
    public static void testWithoutBaseClass() {
        System.out.println("\n📋 TEST 3: Code without Base Class");
        System.out.println("-".repeat(60));

        String playerCode = "public void test() { }";
        CodeTemplate template = new CodeTemplate(playerCode, null);
        String sourceCode = template.generateSourceCode();

        System.out.println("✓ Generated source code without base class:");
        System.out.println(sourceCode);

        assert !sourceCode.contains("extends") : "Should not have extends clause";

        System.out.println("✅ Test 3 PASSED\n");
    }

    // ========== TEST 4: Multiline Code ==========
    public static void testMultilineCode() {
        System.out.println("\n📋 TEST 4: Multiline Code");
        System.out.println("-".repeat(60));

        String playerCode = """
            public void jump() {
                System.out.println("Jumping!");
                moveUp();
            }
            
            public void run() {
                System.out.println("Running!");
                moveRight();
            }
            """;

        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        String sourceCode = template.generateSourceCode();

        System.out.println("✓ Generated source code with multiple methods:");
        System.out.println(sourceCode);

        assert sourceCode.contains("public void jump()") : "Should contain jump method";
        assert sourceCode.contains("public void run()") : "Should contain run method";

        System.out.println("✅ Test 4 PASSED\n");
    }

    // ========== TEST 5: Static Wrap Method ==========
    public static void testStaticWrapMethod() {
        System.out.println("\n📋 TEST 5: Static Wrap Method");
        System.out.println("-".repeat(60));

        String playerCode = "public void test() { }";
        String sourceCode = CodeTemplate.wrapCode(playerCode);

        System.out.println("✓ Using static wrapCode() method:");
        System.out.println(sourceCode);

        assert sourceCode.contains("package game.player;") : "Should have package";
        assert sourceCode.contains("public class PlayerCode") : "Should have class";

        System.out.println("✅ Test 5 PASSED\n");
    }

    // ========== TEST 6: Getters ==========
    public static void testGetters() {
        System.out.println("\n📋 TEST 6: Getters");
        System.out.println("-".repeat(60));

        String playerCode = "public void test() { }";
        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");

        System.out.println("✓ Testing getters:");
        System.out.println("  - Full class name: " + template.getFullClassName());
        System.out.println("  - Class name: " + template.getClassName());
        System.out.println("  - Package name: " + template.getPackageName());
        System.out.println("  - Base class name: " + template.getBaseClassName());
        System.out.println("  - Player code length: " + template.getPlayerCode().length());

        assert template.getFullClassName().equals("game.player.PlayerCode");
        assert template.getClassName().equals("PlayerCode");
        assert template.getPackageName().equals("game.player");
        assert template.getBaseClassName().equals("PlayerActions");

        System.out.println("✅ Test 6 PASSED\n");
    }

    // ========== TEST 7: Empty Code ==========
    public static void testEmptyCode() {
        System.out.println("\n📋 TEST 7: Empty Code Handling");
        System.out.println("-".repeat(60));

        CodeTemplate template1 = new CodeTemplate("");
        String sourceCode1 = template1.generateSourceCode();

        System.out.println("✓ Empty string code:");
        System.out.println(sourceCode1);

        CodeTemplate template2 = new CodeTemplate(null);
        String sourceCode2 = template2.generateSourceCode();

        System.out.println("✓ Null code:");
        System.out.println(sourceCode2);

        assert sourceCode1.contains("public class PlayerCode") : "Should still generate class";
        assert sourceCode2.contains("public class PlayerCode") : "Should handle null code";

        System.out.println("✅ Test 7 PASSED\n");
    }
}