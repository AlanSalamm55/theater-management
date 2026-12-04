package theater.domain;

import java.util.regex.Pattern;

/**
 * The rule for a patron's name, in one place, so every way of adding a patron obeys it.
 *
 * Allowed: letters from any alphabet (Kurdish, Arabic and Latin names all work),
 * digits after the first letter ("Class 10B"), spaces, and the three marks real names
 * use: apostrophe (O'Brien), hyphen (Anne-Marie) and dot (Dr. Karim).
 * Refused: symbols such as @ ! _ # < >, emoji, names that start with a digit or a
 * mark, and names shorter than 2 or longer than 50 characters.
 */
public final class PatronName {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 50;

    // \p{L} letter, \p{M} combining mark (needed by Arabic script), \p{N} digit,
    // ‌ zero-width non-joiner (used in Kurdish and Persian spelling).
    private static final Pattern ALLOWED = Pattern.compile("\\p{L}[\\p{L}\\p{M}\\p{N}\\u200C .'\\-]*");

    private PatronName() {
    }

    /** Trims, squeezes repeated spaces, and returns the name, or explains why it is refused. */
    public static String clean(String raw) {
        String name = raw == null ? "" : raw.strip().replaceAll("\\s+", " ");
        if (name.isEmpty()) {
            throw new InvalidNameException("Type the patron's name first");
        }
        if (name.length() < MIN_LENGTH || name.length() > MAX_LENGTH) {
            throw new InvalidNameException("A name must be " + MIN_LENGTH + " to " + MAX_LENGTH
                    + " characters long");
        }
        if (!ALLOWED.matcher(name).matches()) {
            throw new InvalidNameException("\"" + name + "\" is not a valid name: start with a letter, and use"
                    + " only letters, digits, spaces, apostrophes ('), hyphens (-) and dots (.)");
        }
        return name;
    }
}
