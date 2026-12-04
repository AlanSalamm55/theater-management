package theater.domain.port;

import java.util.Objects;
import theater.domain.PatronId;

/** One message to one patron. The exact payload the spy test checks. */
public record Notice(PatronId recipient, String text) {

    public Notice {
        Objects.requireNonNull(recipient, "recipient");
        Objects.requireNonNull(text, "text");
    }
}
