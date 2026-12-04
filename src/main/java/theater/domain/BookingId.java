package theater.domain;

import java.util.Objects;

/** Identifies one booking, the reference printed on a ticket. A value, not an entity. */
public record BookingId(String value) {

    public BookingId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("booking id must not be blank");
        }
    }

    public static BookingId of(String value) {
        return new BookingId(value.trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
