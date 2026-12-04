package theater.domain.port;

import java.util.Optional;
import theater.domain.Patron;
import theater.domain.PatronId;

/**
 * Who a patron is, in the box office's own words. The legacy registry speaks in codes;
 * an adapter in infrastructure translates.
 *
 * Empty means a completed lookup found no active patron. DirectoryException means the
 * lookup could not be trusted. The two are never confused.
 */
public interface PatronDirectory {

    Optional<Patron> find(PatronId id);
}
