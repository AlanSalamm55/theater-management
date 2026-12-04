package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.port.PatronDirectory;
import theater.domain.port.WalkInRegister;

/**
 * Walk-in customers, kept by the box office itself because the legacy registry is
 * read-only to us. Each walk-in gets a card number W1, W2, ... and is always STANDARD:
 * membership is granted by the membership office, not at the counter.
 */
public final class InMemoryWalkInPatrons implements PatronDirectory, WalkInRegister {

    private final Map<PatronId, Patron> patrons = new LinkedHashMap<>();
    private int sequence;

    @Override
    public synchronized Patron register(String name) {
        Patron patron = new Patron(PatronId.of("W" + (++sequence)), name, PatronCategory.STANDARD);
        patrons.put(patron.id(), patron);
        return patron;
    }

    @Override
    public synchronized Optional<Patron> find(PatronId id) {
        return Optional.ofNullable(patrons.get(id));
    }
}
