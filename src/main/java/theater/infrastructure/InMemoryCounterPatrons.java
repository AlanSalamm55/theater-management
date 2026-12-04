package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.port.PatronDirectory;
import theater.domain.port.PatronRegister;

/**
 * Patrons added at the box office counter, kept by the box office itself because the
 * legacy registry is read-only to us. Card numbers C1, C2, ... (C for counter) so they
 * never clash with the registry's P numbers.
 */
public final class InMemoryCounterPatrons implements PatronDirectory, PatronRegister {

    private final Map<PatronId, Patron> patrons = new LinkedHashMap<>();
    private int sequence;

    @Override
    public synchronized Patron register(String name, PatronCategory category) {
        Patron patron = new Patron(PatronId.of("C" + (++sequence)), name, category);
        patrons.put(patron.id(), patron);
        return patron;
    }

    @Override
    public synchronized Optional<Patron> find(PatronId id) {
        return Optional.ofNullable(patrons.get(id));
    }
}
