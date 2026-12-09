/**
 * Shared input checks for the library menu. Day 6: keeping validation in
 * one small class means add, edit and delete all follow the same rules
 * instead of each menu option checking input its own way.
 */
public final class InputValidator {
    /** Upper bound for copies of one title, to catch typing mistakes. */
    public static final int MAX_TOTAL_COPIES = 1000;

    private InputValidator() {
        // Utility class: no instances.
    }

    /**
     * A usable ID is non-blank and contains only letters, digits, '-'
     * or '_'. Spaces and commas are rejected because IDs are written to
     * CSV files, where a comma would break the columns.
     */
    public static boolean isValidId(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        for (char c : id.trim().toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != '-' && c != '_') {
                return false;
            }
        }
        return true;
    }

    /** Trims the text and collapses repeated inner spaces to one. */
    public static String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replaceAll("\\s+", " ");
    }

    /**
     * Parses a whole number in the range min..max.
     * Returns null when the text is not a whole number in that range,
     * so callers can show one clear message instead of catching
     * NumberFormatException everywhere.
     */
    public static Integer parseIntInRange(String text, int min, int max) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            int value = Integer.parseInt(text.trim());
            return (value >= min && value <= max) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** True only for an explicit yes: "y" or "yes", any case. */
    public static boolean isYes(String text) {
        if (text == null) {
            return false;
        }
        String answer = text.trim().toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }
}
