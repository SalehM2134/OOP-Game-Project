package game.core;

/**
 * Helper classes used by missions.
 * These classes are available to player code during execution.
 *
 * Each mission uses different classes:
 * - Mission 1: Box (getKey)
 * - Mission 2: Generator (setPower)
 * - Mission 3: Guard (openGate)
 * - Mission 4: Machine + Startable interface (start)
 */
public class MissionHelpers {
    // This class just groups the helper classes together
}

// ==================== MISSION 1: Box ====================

/**
 * Box class for Mission 1.
 * Contains a secret key that can be accessed via getter.
 */
class Box {
    private String key = "SECRET_KEY_12345";

    /**
     * Gets the secret key from the box.
     * Player must call this method to complete Mission 1.
     */
    public String getKey() {
        System.out.println("Key retrieved!");
        return key;
    }

    // No direct access - must use getter!
}

// ==================== MISSION 2: Generator ====================

/**
 * Generator class for Mission 2.
 * Has power level that must be set using setter method.
 */
class Generator {
    private int power = 0;

    /**
     * Sets the power level.
     * Player must call this method to complete Mission 2.
     */
    public void setPower(int power) {
        this.power = power;
        System.out.println("Power set to: " + power);
    }

    /**
     * Gets current power level.
     */
    public int getPower() {
        return power;
    }
}

// ==================== MISSION 3: Guard ====================

/**
 * Guard class for Mission 3.
 * Can open gates - player must create instance and call method.
 */
class Guard {
    private String name = "Guard";

    /**
     * Opens the gate.
     * Player must create Guard and call this method for Mission 3.
     */
    public void openGate() {
        System.out.println("Gate opened!");
    }

    public String getName() {
        return name;
    }
}

// ==================== MISSION 4: Machine + Interface ====================

/**
 * Interface for Mission 4.
 * Demonstrates interface usage.
 */
interface Startable {
    void start();
}

/**
 * Machine class for Mission 4.
 * Implements Startable interface - player must call start() method.
 */
class Machine implements Startable {

    @Override
    public void start() {
        System.out.println("Machine started!");
    }

    public void stop() {
        System.out.println("Machine stopped!");
    }
}