package theater.domain.port;

import theater.domain.Patron;
import theater.domain.PatronCategory;

/**
 * Somewhere to record a patron added at the counter. Kept apart from PatronDirectory
 * (ISP): most code only needs to look patrons up, never to add them.
 * Names arrive already checked against the name rule (domain.PatronName).
 */
public interface PatronRegister {

    /** A registered patron of the given type, with their own card number (C1, C2, ...). */
    Patron register(String name, PatronCategory category);

    /** A walk-in: always STANDARD, with their own card number (W1, W2, ...). */
    Patron registerWalkIn(String name);
}
