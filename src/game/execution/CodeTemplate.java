package game.execution;

/**
 * Generates a complete Java class from player's code snippet.
 * Wraps the player's code in necessary boilerplate (package, imports, class declaration).
 *
 * Example:
 * Player writes: "public void jump() { moveLeft(); }"
 * Template generates: Complete Java class with package, imports, and player code inside.
 *
 * @author Your Team
 * @version 1.0
 */
public class CodeTemplate {

    // ========== CONSTANTS ==========

    /**
     * Package name for generated player code classes
     */
    private static final String PACKAGE_NAME = "game.player";

    /**
     * Default class name for player code
     */
    private static final String CLASS_NAME = "PlayerCode";

    /**
     * Default imports that player code might need
     */
    private static final String[] DEFAULT_IMPORTS = {
            "game.core.PlayerActions",
            "game.model.Character",
            "java.util.*"
    };


    // ========== FIELDS ==========

    /**
     * The code written by the player (methods, fields, etc.)
     */
    private String playerCode;

    /**
     * Base class that the generated class should extend (optional)
     */
    private String baseClassName;

    /**
     * Custom imports to include (optional)
     */
    private String[] customImports;


    // ========== CONSTRUCTORS ==========

    /**
     * Creates a code template with player code only.
     * Uses default base class and imports.
     *
     * @param playerCode The code written by the player
     */
    public CodeTemplate(String playerCode) {
        this(playerCode, "PlayerActions", DEFAULT_IMPORTS);
    }

    /**
     * Creates a code template with player code and base class.
     * Uses default imports.
     *
     * @param playerCode The code written by the player
     * @param baseClassName The class to extend (e.g., "PlayerActions")
     */
    public CodeTemplate(String playerCode, String baseClassName) {
        this(playerCode, baseClassName, DEFAULT_IMPORTS);
    }

    /**
     * Creates a code template with full customization.
     *
     * @param playerCode The code written by the player
     * @param baseClassName The class to extend
     * @param customImports Array of import statements
     */
    public CodeTemplate(String playerCode, String baseClassName, String[] customImports) {
        this.playerCode = playerCode != null ? playerCode : "";
        this.baseClassName = baseClassName;
        this.customImports = customImports != null ? customImports : DEFAULT_IMPORTS;
    }


    // ========== MAIN METHODS ==========

    /**
     * Generates the complete Java source code.
     *
     * @return Full Java class as a String, ready to compile
     */
    public String generateSourceCode() {
        StringBuilder sb = new StringBuilder();

        // 1. Package declaration
        sb.append("package ").append(PACKAGE_NAME).append(";\n\n");

        // 2. Import statements
        for (String importStatement : customImports) {
            sb.append("import ").append(importStatement).append(";\n");
        }
        sb.append("\n");

        // 3. Class declaration
        sb.append("public class ").append(CLASS_NAME);

        // 4. Extends clause (if base class specified)
        if (baseClassName != null && !baseClassName.isEmpty()) {
            sb.append(" extends ").append(baseClassName);
        }

        sb.append(" {\n\n");

        // 5. Player's code (indented)
        String indentedPlayerCode = indentCode(playerCode, 1);
        sb.append(indentedPlayerCode);

        // Make sure there's a newline before closing brace
        if (!indentedPlayerCode.endsWith("\n")) {
            sb.append("\n");
        }

        // 6. Close class
        sb.append("}\n");

        return sb.toString();
    }

    /**
     * Indents code by the specified number of levels (4 spaces per level).
     *
     * @param code The code to indent
     * @param levels Number of indentation levels
     * @return Indented code
     */
    private String indentCode(String code, int levels) {
        if (code == null || code.isEmpty()) {
            return "";
        }

        String indent = "    ".repeat(levels); // 4 spaces per level
        String[] lines = code.split("\n");
        StringBuilder result = new StringBuilder();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                result.append(indent).append(line).append("\n");
            } else {
                result.append("\n"); // Preserve empty lines
            }
        }

        return result.toString();
    }


    // ========== GETTERS ==========

    /**
     * Gets the fully qualified class name (package + class name).
     * Example: "game.player.PlayerCode"
     *
     * @return Fully qualified class name
     */
    public String getFullClassName() {
        return PACKAGE_NAME + "." + CLASS_NAME;
    }

    /**
     * Gets just the class name without package.
     * Example: "PlayerCode"
     *
     * @return Simple class name
     */
    public String getClassName() {
        return CLASS_NAME;
    }

    /**
     * Gets the package name.
     * Example: "game.player"
     *
     * @return Package name
     */
    public String getPackageName() {
        return PACKAGE_NAME;
    }

    /**
     * Gets the player's code.
     *
     * @return Player code
     */
    public String getPlayerCode() {
        return playerCode;
    }

    /**
     * Gets the base class name.
     *
     * @return Base class name
     */
    public String getBaseClassName() {
        return baseClassName;
    }


    // ========== SETTERS ==========

    /**
     * Sets the player code.
     *
     * @param playerCode The code to set
     */
    public void setPlayerCode(String playerCode) {
        this.playerCode = playerCode != null ? playerCode : "";
    }

    /**
     * Sets the base class name.
     *
     * @param baseClassName The base class name to set
     */
    public void setBaseClassName(String baseClassName) {
        this.baseClassName = baseClassName;
    }

    /**
     * Sets custom imports.
     *
     * @param customImports Array of import statements
     */
    public void setCustomImports(String[] customImports) {
        this.customImports = customImports != null ? customImports : DEFAULT_IMPORTS;
    }


    // ========== STATIC HELPER METHODS ==========

    /**
     * Quick static method to wrap player code with default settings.
     *
     * @param playerCode The code to wrap
     * @return Complete Java source code
     */
    public static String wrapCode(String playerCode) {
        CodeTemplate template = new CodeTemplate(playerCode, "PlayerActions");
        return template.generateSourceCode();
    }

    /**
     * Wraps player code with custom base class.
     *
     * @param playerCode The code to wrap
     * @param baseClassName The class to extend
     * @return Complete Java source code
     */
    public static String wrapCode(String playerCode, String baseClassName) {
        CodeTemplate template = new CodeTemplate(playerCode, baseClassName);
        return template.generateSourceCode();
    }


    // ========== OVERRIDE METHODS ==========

    @Override
    public String toString() {
        return "CodeTemplate{" +
                "className='" + getFullClassName() + "', " +
                "baseClass='" + baseClassName + "', " +
                "codeLength=" + (playerCode != null ? playerCode.length() : 0) +
                "}";
    }
}