package game.model;

/**
 * TEMPORARY placeholder class for testing the execution engine.
 *
 * NOTE TO MODEL TEAM:
 * Replace this with your actual Character implementation!
 *
 * This class represents a game character.
 */
public class Character {

    private String name;
    private int x;
    private int y;

    public Character() {
        this.name = "Player";
        this.x = 0;
        this.y = 0;
    }

    public Character(String name) {
        this.name = name;
        this.x = 0;
        this.y = 0;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    // Movement
    public void moveTo(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "Character{name='" + name + "', x=" + x + ", y=" + y + "}";
    }
}