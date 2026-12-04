package theater.application;

import java.util.Objects;
import theater.domain.Patron;
import theater.domain.port.WalkInRegister;

/**
 * US-09: a customer who is not in the patron registry walks up to the counter.
 * They get their own card number, so the seat limit counts per person, not for all
 * walk-ins together. Kept out of BoxOfficeService: selling and registering change for
 * different reasons (SRP).
 */
public final class CustomerDesk {

    private final WalkInRegister register;

    public CustomerDesk(WalkInRegister register) {
        this.register = Objects.requireNonNull(register, "register");
    }

    public Patron registerWalkIn(String name) {
        String clean = name == null ? "" : name.strip();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Type the customer's name first");
        }
        return register.register(clean);
    }
}
