package game.core;

/**
 * Represents a coding mission given by an NPC.
 */
public class Mission {
    private int id;
    private String npcName;
    private String title;
    private String description;
    private String hint;
    private String requiredMethodName;
    private String expectedOutput;
    private boolean completed;

    public Mission(int id, String npcName, String title, String description,
                   String hint, String requiredMethodName, String expectedOutput) {
        this.id = id;
        this.npcName = npcName;
        this.title = title;
        this.description = description;
        this.hint = hint;
        this.requiredMethodName = requiredMethodName;
        this.expectedOutput = expectedOutput;
        this.completed = false;
    }

    // Getters
    public int getId() { return id; }
    public String getNpcName() { return npcName; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getHint() { return hint; }
    public String getRequiredMethodName() { return requiredMethodName; }
    public String getExpectedOutput() { return expectedOutput; }
    public boolean isCompleted() { return completed; }

    // Setters
    public void setCompleted(boolean completed) { this.completed = completed; }

    /**
     * Returns formatted mission text for display
     */
    public String getFormattedDescription() {
        return String.format("""
            ╔═══════════════════════════════════════════════════╗
            ║  MISSION %d: %s
            ╠═══════════════════════════════════════════════════╣
            ║  NPC: %s
            ║  
            ║  %s
            ║  
            ║  💡 Hint: %s
            ║  
            ║  📝 Required: Write method '%s()'
            ╚═══════════════════════════════════════════════════╝
            """,
                id, title, npcName, description, hint, requiredMethodName);
    }
}