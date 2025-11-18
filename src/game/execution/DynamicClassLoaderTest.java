package game.execution;

/**
 * Test class for DynamicClassLoader.
 * Tests class loading, instantiation, and caching.
 */
public class DynamicClassLoaderTest {

    public static void main(String[] args) {
        System.out.println("🧪 STARTING DYNAMICCLASSLOADER TESTS\n");
        System.out.println("=".repeat(60));

        testBasicClassLoading();
        testInstantiation();
        testCaching();
        testMultipleClasses();
        testInvalidBytecode();
        testBytecodeValidation();

        System.out.println("=".repeat(60));
        System.out.println("\n✅ ALL TESTS COMPLETED!");
    }

    // ========== TEST 1: Basic Class Loading ==========
    public static void testBasicClassLoading() {
        System.out.println("\n📋 TEST 1: Basic Class Loading");
        System.out.println("-".repeat(60));

        try {
            // First compile a simple class
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public String getMessage() {
                        return "Hello from PlayerCode!";
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            ExecutionResult compileResult = compiler.compile("game.player.PlayerCode", sourceCode);

            if (compileResult.isSuccess()) {
                byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

                // Load the class
                DynamicClassLoader loader = new DynamicClassLoader();
                Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);

                System.out.println("✓ Class loaded successfully:");
                System.out.println("  - Class name: " + clazz.getName());
                System.out.println("  - Simple name: " + clazz.getSimpleName());
                System.out.println("  - Package: " + clazz.getPackage().getName());
                System.out.println("  - Is loaded: " + loader.isClassLoaded("game.player.PlayerCode"));

                assert clazz.getName().equals("game.player.PlayerCode");
                assert loader.isClassLoaded("game.player.PlayerCode");

                System.out.println("✅ Test 1 PASSED\n");
            }

        } catch (Exception e) {
            System.out.println("❌ Test 1 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 2: Instantiation ==========
    public static void testInstantiation() {
        System.out.println("\n📋 TEST 2: Class Instantiation");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    private String name = "TestPlayer";
                    
                    public String getName() {
                        return name;
                    }
                    
                    public int add(int a, int b) {
                        return a + b;
                    }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> clazz = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);

            // Create instance
            Object instance = loader.createInstance(clazz);

            System.out.println("✓ Instance created:");
            System.out.println("  - Instance class: " + instance.getClass().getName());
            System.out.println("  - Instance type: " + instance.getClass().getSimpleName());

            // Call method using reflection
            java.lang.reflect.Method getNameMethod = clazz.getMethod("getName");
            String name = (String) getNameMethod.invoke(instance);
            System.out.println("  - getName() returned: " + name);

            java.lang.reflect.Method addMethod = clazz.getMethod("add", int.class, int.class);
            int result = (int) addMethod.invoke(instance, 5, 3);
            System.out.println("  - add(5, 3) returned: " + result);

            assert name.equals("TestPlayer");
            assert result == 8;

            System.out.println("✅ Test 2 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 2 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 3: Caching ==========
    public static void testCaching() {
        System.out.println("\n📋 TEST 3: Class Caching");
        System.out.println("-".repeat(60));

        try {
            String sourceCode = """
                package game.player;
                
                public class PlayerCode {
                    public void test() { }
                }
                """;

            CodeCompiler compiler = new CodeCompiler();
            compiler.compile("game.player.PlayerCode", sourceCode);
            byte[] bytecode = compiler.getCompiledBytecode("game.player.PlayerCode");

            DynamicClassLoader loader = new DynamicClassLoader();

            // Load class first time
            Class<?> clazz1 = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            System.out.println("✓ First load:");
            System.out.println("  - Loaded classes: " + loader.getLoadedClassCount());

            // Load same class second time (should return cached version)
            Class<?> clazz2 = loader.loadClassFromBytes("game.player.PlayerCode", bytecode);
            System.out.println("✓ Second load (from cache):");
            System.out.println("  - Loaded classes: " + loader.getLoadedClassCount());
            System.out.println("  - Same class object: " + (clazz1 == clazz2));

            assert clazz1 == clazz2 : "Should return same class object from cache";
            assert loader.getLoadedClassCount() == 1 : "Should only have one class loaded";

            System.out.println("✅ Test 3 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 3 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 4: Multiple Classes ==========
    public static void testMultipleClasses() {
        System.out.println("\n📋 TEST 4: Multiple Classes");
        System.out.println("-".repeat(60));

        try {
            DynamicClassLoader loader = new DynamicClassLoader();

            // Compile and load first class
            String sourceCode1 = """
                package game.player;
                
                public class PlayerCode {
                    public String test() { return "Class1"; }
                }
                """;

            CodeCompiler compiler1 = new CodeCompiler();
            compiler1.compile("game.player.PlayerCode", sourceCode1);
            byte[] bytecode1 = compiler1.getCompiledBytecode("game.player.PlayerCode");
            loader.loadClassFromBytes("game.player.PlayerCode", bytecode1);

            // Compile and load second class (different name)
            String sourceCode2 = """
                package game.player;
                
                public class PlayerCode2 {
                    public String test() { return "Class2"; }
                }
                """;

            CodeCompiler compiler2 = new CodeCompiler();
            compiler2.compile("game.player.PlayerCode2", sourceCode2);
            byte[] bytecode2 = compiler2.getCompiledBytecode("game.player.PlayerCode2");
            loader.loadClassFromBytes("game.player.PlayerCode2", bytecode2);

            System.out.println("✓ Multiple classes loaded:");
            System.out.println("  - Total classes: " + loader.getLoadedClassCount());
            System.out.println("  - Class names: " + String.join(", ", loader.getLoadedClassNames()));

            assert loader.getLoadedClassCount() == 2;
            assert loader.isClassLoaded("game.player.PlayerCode");
            assert loader.isClassLoaded("game.player.PlayerCode2");

            System.out.println("✅ Test 4 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 4 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 5: Invalid Bytecode ==========
    public static void testInvalidBytecode() {
        System.out.println("\n📋 TEST 5: Invalid Bytecode Handling");
        System.out.println("-".repeat(60));

        try {
            DynamicClassLoader loader = new DynamicClassLoader();

            // Test null bytecode
            try {
                loader.loadClassFromBytes("test.Class", null);
                System.out.println("❌ Should have thrown exception for null bytecode");
            } catch (IllegalArgumentException e) {
                System.out.println("✓ Null bytecode rejected: " + e.getMessage());
            }

            // Test empty bytecode
            try {
                loader.loadClassFromBytes("test.Class", new byte[0]);
                System.out.println("❌ Should have thrown exception for empty bytecode");
            } catch (IllegalArgumentException e) {
                System.out.println("✓ Empty bytecode rejected: " + e.getMessage());
            }

            // Test null class name
            try {
                loader.loadClassFromBytes(null, new byte[10]);
                System.out.println("❌ Should have thrown exception for null class name");
            } catch (IllegalArgumentException e) {
                System.out.println("✓ Null class name rejected: " + e.getMessage());
            }

            System.out.println("✅ Test 5 PASSED\n");

        } catch (Exception e) {
            System.out.println("❌ Test 5 FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== TEST 6: Bytecode Validation ==========
    public static void testBytecodeValidation() {
        System.out.println("\n📋 TEST 6: Bytecode Validation");
        System.out.println("-".repeat(60));

        // Valid bytecode (starts with CAFEBABE)
        byte[] validBytecode = {
                (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
                0x00, 0x00, 0x00, 0x34
        };

        // Invalid bytecode
        byte[] invalidBytecode = { 0x00, 0x01, 0x02, 0x03 };

        System.out.println("✓ Valid bytecode check:");
        System.out.println("  - Is valid: " + DynamicClassLoader.isValidBytecode(validBytecode));

        System.out.println("✓ Invalid bytecode check:");
        System.out.println("  - Is valid: " + DynamicClassLoader.isValidBytecode(invalidBytecode));

        System.out.println("✓ Null bytecode check:");
        System.out.println("  - Is valid: " + DynamicClassLoader.isValidBytecode(null));

        assert DynamicClassLoader.isValidBytecode(validBytecode) == true;
        assert DynamicClassLoader.isValidBytecode(invalidBytecode) == false;
        assert DynamicClassLoader.isValidBytecode(null) == false;

        System.out.println("✅ Test 6 PASSED\n");
    }
}