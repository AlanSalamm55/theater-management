package theater.domain.port;

import theater.domain.Patron;

/**
 * Somewhere to record a customer who is not in the legacy registry. Kept apart from
 * PatronDirectory (ISP): most code only needs to look patrons up, never to add them.
 */
public interface WalkInRegister {

    /** Records a new standard customer and gives them their own card number. */
    Patron register(String name);
}
