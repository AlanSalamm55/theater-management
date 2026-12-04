package theater.domain;

/** What a clerk sees for one seat at one instant. An answer to a question, never stored. */
public enum SeatState {
    FREE,
    HELD,
    SOLD,
    OUT_OF_SERVICE
}
