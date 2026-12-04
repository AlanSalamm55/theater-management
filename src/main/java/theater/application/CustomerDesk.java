package theater.application;

import java.util.Objects;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.port.PatronRegister;

/**
 * US-09: add a patron at the counter, for example someone who is not in the legacy
 * registry. Each patron gets their own card number, so seat limits count per person.
 * The type decides the privileges (PatronPolicy); a GROUP still needs an outreach
 * approval before it can buy (CR-01). Kept out of BoxOfficeService: selling and
 * registering change for different reasons (SRP).
 */
public final class CustomerDesk {

    private final PatronRegister register;

    public CustomerDesk(PatronRegister register) {
        this.register = Objects.requireNonNull(register, "register");
    }

    public Patron addPatron(String name, PatronCategory category) {
        String clean = name == null ? "" : name.strip();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Type the patron's name first");
        }
        if (category == null) {
            throw new IllegalArgumentException("Choose the patron's type first");
        }
        return register.register(clean, category);
    }
}
