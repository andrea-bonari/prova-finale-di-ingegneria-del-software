package it.polimi.ingsw.view.tui;

/**
 * Utility class containing ANSI escape codes for textual terminal formatting.<p>
 * This class provides standard string constants used to format console output with
 * various colors and text styles in the TUI.
 */
public class ANSI {
    /**
     * Reset text formatting and color to the terminal's default style.
     */
    public static final String RESET = "\u001B[0m";

    /**
     * Applies a bold text style formatting modifier.
     */
    public static final String BOLD = "\u001B[1m";

    /**
     * Applies an italic text style formatting modifier.
     */
    public static final String ITALIC = "\u001B[3m";

    /**
     * Applies a strikethrough text style formatting modifier.
     */
    public static final String STRIKETHROUGH = "\u001B[9m";

    /**
     * Applies a cyan foreground color modifier
     */
    public static final String CYAN = "\u001B[36m";

    /**
     * Applies a yellow foreground color modifier
     */
    public static final String YELLOW = "\u001B[33m";

    /**
     * Applies a green foreground color modifier
     */
    public static final String GREEN = "\u001B[32m";

    /**
     * Applies a red foreground color modifier
     */
    public static final String RED = "\u001B[31m";

    /**
     * Applies an orange foreground color modifier
     */
    public static final String ORANGE = "\u001B[38;5;208m";

    /**
     * Applies a blue foreground color modifier
     */
    public static final String BLUE = "\u001B[34m";
}
