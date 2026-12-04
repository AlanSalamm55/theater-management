package theater.infrastructure;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import theater.domain.Patron;
import theater.domain.PatronId;
import theater.domain.port.PatronDirectory;

/**
 * Composite: asks several directories in order and returns the first patron found.
 * The counter's own patron list goes first, so a patron added at the counter can still
 * buy while the legacy registry is down. Neither directory had to change to make this work (OCP).
 */
public final class FirstMatchPatronDirectory implements PatronDirectory {

    private final List<PatronDirectory> directories;

    public FirstMatchPatronDirectory(PatronDirectory... directories) {
        this.directories = List.of(directories);
        this.directories.forEach(d -> Objects.requireNonNull(d, "directory"));
    }

    @Override
    public Optional<Patron> find(PatronId id) {
        for (PatronDirectory directory : directories) {
            Optional<Patron> found = directory.find(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }
}
