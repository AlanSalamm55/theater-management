package theater.infrastructure;

import java.util.Objects;
import java.util.Optional;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.port.DirectoryException;
import theater.domain.port.PatronDirectory;

/**
 * Object Adapter: implements the box office's PatronDirectory by holding the legacy
 * registry and translating its answers. Each line keeps one row of the translation table
 * in docs/milestone-3/01-adapter-and-creational-patterns.md.
 *
 * No catch of RuntimeException and no default category: an unexpected exception passes
 * straight through, and an unknown code is a failure, never a guess.
 */
public final class LegacyPatronRegistryAdapter implements PatronDirectory {

    private final LegacyPatronRegistry registry;

    public LegacyPatronRegistryAdapter(LegacyPatronRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public Optional<Patron> find(PatronId id) {
        LegacyPatronRegistry.Row row;
        try {
            row = registry.lookup(id.value());
        } catch (LegacyPatronRegistry.RegistryFailure failure) {
            throw new DirectoryException("Patron registry unavailable", failure);
        }
        if (row == null) {
            return Optional.empty();                                      // no such patron
        }
        if (!id.value().equals(row.code())) {
            throw new DirectoryException("Registry returned a different patron: " + row.code());
        }
        PatronCategory category = categoryOf(row.tier());
        if ("X".equals(row.status())) {
            return Optional.empty();                                      // lapsed
        }
        if (!"A".equals(row.status())) {
            throw new DirectoryException("Unknown registry status: " + row.status());
        }
        return Optional.of(new Patron(id, row.name(), category));         // our own type
    }

    private PatronCategory categoryOf(String tier) {
        if ("S".equals(tier)) {
            return PatronCategory.STANDARD;
        }
        if ("M".equals(tier)) {
            return PatronCategory.MEMBER;
        }
        if ("G".equals(tier)) {
            return PatronCategory.GROUP;
        }
        throw new DirectoryException("Unknown registry tier: " + tier);
    }
}
