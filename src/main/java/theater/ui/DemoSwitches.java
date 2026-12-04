package theater.ui;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * The three switches on the GUI's bottom bar, handed in by the composition root so the
 * frame never touches infrastructure classes itself.
 */
record DemoSwitches(Consumer<Boolean> groupBooking, Consumer<Boolean> noticeFailure,
                    Consumer<Boolean> registryOutage) {

    DemoSwitches {
        Objects.requireNonNull(groupBooking, "groupBooking");
        Objects.requireNonNull(noticeFailure, "noticeFailure");
        Objects.requireNonNull(registryOutage, "registryOutage");
    }
}
