package theater.domain;

/**
 * The kinds of patron the house treats differently. GROUP is CR-01 (Milestone 4): an
 * external school or company group, sold only with an approval record and only while
 * the group.booking.enabled flag is on.
 */
public enum PatronCategory {
    STANDARD,
    MEMBER,
    GROUP
}
