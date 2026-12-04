package theater.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.port.DirectoryException;

/** Adapter: one test per row of the translation and failure table in docs/milestone-3/01. */
class LegacyPatronRegistryAdapterTest {

    private final SyntheticPatronRegistry registry = SyntheticPatronRegistry.sample();
    private final LegacyPatronRegistryAdapter adapter = new LegacyPatronRegistryAdapter(registry);

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"P100, STANDARD", "P200, MEMBER", "P300, GROUP"})
    void validTierCodesBecomeOurCategories(String code, PatronCategory category) {
        Optional<Patron> patron = adapter.find(PatronId.of(code));

        assertEquals(category, patron.orElseThrow().category());
    }

    @Test
    void anUnknownCodeIsAnEmptyAnswer() {
        assertTrue(adapter.find(PatronId.of("P999")).isEmpty());
    }

    @Test
    void aLapsedPatronIsAnEmptyAnswer() {
        assertTrue(adapter.find(PatronId.of("P400")).isEmpty());
    }

    @Test
    void anUnknownTierIsAFailureNotAGuess() {
        assertThrows(DirectoryException.class, () -> adapter.find(PatronId.of("P500")));
    }

    @Test
    void anUnknownStatusIsAFailure() {
        registry.add("P600", "Odd Status", "S", "?");

        assertThrows(DirectoryException.class, () -> adapter.find(PatronId.of("P600")));
    }

    @Test
    void aRowForSomeoneElseIsAFailure() {
        LegacyPatronRegistryAdapter confused = new LegacyPatronRegistryAdapter(
                code -> new LegacyPatronRegistry.Row("P777", "Wrong Person", "S", "A"));

        assertThrows(DirectoryException.class, () -> confused.find(PatronId.of("P100")));
    }

    @Test
    void anOutageIsAFailureThatKeepsTheCause() {
        registry.switchOff();

        DirectoryException failure = assertThrows(DirectoryException.class,
                () -> adapter.find(PatronId.of("P100")));

        assertTrue(failure.getCause() instanceof LegacyPatronRegistry.RegistryFailure);
    }

    @Test
    void anUnexpectedExceptionPassesStraightThrough() {
        IllegalStateException bug = new IllegalStateException("bug");
        LegacyPatronRegistryAdapter broken = new LegacyPatronRegistryAdapter(code -> {
            throw bug;
        });

        assertSame(bug, assertThrows(IllegalStateException.class, () -> broken.find(PatronId.of("P100"))));
    }
}
