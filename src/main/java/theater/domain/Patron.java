package theater.domain;

import java.util.Objects;

/** Who is buying, as the box office needs to know them: an id, a name and a category. A value. */
public record Patron(PatronId id, String name, PatronCategory category) {

    public Patron {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(category, "category");
    }
}
