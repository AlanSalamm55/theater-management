package theater.domain.port;

import theater.domain.Patron;
import theater.domain.PatronCategory;

/**
 * Somewhere to record a patron added at the counter. Kept apart from PatronDirectory
 * (ISP): most code only needs to look patrons up, never to add them.
 */
public interface PatronRegister {

    /** Records a new patron of the given type and gives them their own card number. */
    Patron register(String name, PatronCategory category);
}
