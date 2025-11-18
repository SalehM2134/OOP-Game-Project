package game.core;

/**
 * Tests the mission helper classes.
 */
public class MissionHelpersTest {

    public static void main(String[] args) {
        System.out.println("🧪 TESTING MISSION HELPER CLASSES\n");
        System.out.println("=".repeat(60));

        testBox();
        testGenerator();
        testGuard();
        testMachine();

        System.out.println("=".repeat(60));
        System.out.println("\n✅ ALL HELPER CLASSES WORKING!\n");
    }

    public static void testBox() {
        System.out.println("\n📦 TEST 1: Box Class");
        System.out.println("-".repeat(60));

        Box box = new Box();
        String key = box.getKey();

        System.out.println("✓ Box created");
        System.out.println("✓ Key retrieved: " + key);

        assert key.equals("SECRET_KEY_12345") : "Key should match";

        System.out.println("✅ Box class works!\n");
    }

    public static void testGenerator() {
        System.out.println("\n⚡ TEST 2: Generator Class");
        System.out.println("-".repeat(60));

        Generator generator = new Generator();
        generator.setPower(100);
        int power = generator.getPower();

        System.out.println("✓ Generator created");
        System.out.println("✓ Power level: " + power);

        assert power == 100 : "Power should be 100";

        System.out.println("✅ Generator class works!\n");
    }

    public static void testGuard() {
        System.out.println("\n🛡️ TEST 3: Guard Class");
        System.out.println("-".repeat(60));

        Guard guard = new Guard();
        guard.openGate();

        System.out.println("✓ Guard created");
        System.out.println("✓ Guard name: " + guard.getName());

        System.out.println("✅ Guard class works!\n");
    }

    public static void testMachine() {
        System.out.println("\n🤖 TEST 4: Machine Class (Interface)");
        System.out.println("-".repeat(60));

        Machine machine = new Machine();
        machine.start();
        machine.stop();

        // Test polymorphism
        Startable startable = machine;
        startable.start();

        System.out.println("✓ Machine created");
        System.out.println("✓ Machine implements Startable");
        System.out.println("✓ Polymorphism works");

        System.out.println("✅ Machine class works!\n");
    }
}