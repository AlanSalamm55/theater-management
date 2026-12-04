package theater.application;

import java.util.Objects;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronName;
import theater.domain.port.PatronRegister;

/**
 * US-09 and US-10: add a patron at the counter. Every patron, walk-ins included, gets
 * their own card number, so seat limits count per person. Every name goes through the
 * name rule (PatronName). Kept out of BoxOfficeService: selling and registering change
 * for different reasons (SRP).
 */
public final class CustomerDesk {

    /** What a walk-in is called when they would rather not give a name. */
    public static final String UNNAMED_WALK_IN = "Walk-in customer";

    private final PatronRegister register;

    public CustomerDesk(PatronRegister register) {
        this.register = Objects.requireNonNull(register, "register");
    }

    /** US-09: a registered patron. The type decides the privileges; a GROUP still needs CR-01 approval. */
    public Patron addPatron(String name, PatronCategory category) {
        String clean = PatronName.clean(name);
        if (category == null) {
            throw new IllegalArgumentException("Choose the patron's type first");
        }
        return register.register(clean, category);
    }

    /** US-10: someone who just wants a ticket. Always standard; the name is optional. */
    public Patron addWalkIn(String name) {
        boolean noName = name == null || name.isBlank();
        return register.registerWalkIn(noName ? UNNAMED_WALK_IN : PatronName.clean(name));
    }
}
