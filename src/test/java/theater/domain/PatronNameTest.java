package theater.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The name rule: real names in any alphabet pass, symbols and junk are refused. */
class PatronNameTest {

    @ParameterizedTest(name = "accepted: {0}")
    @ValueSource(strings = {"Sara Ali", "O'Brien", "Anne-Marie", "Dr. Karim", "Class 10B",
        "ڕاوە ئەحمەد", "محمد علي", "Jo", "Erbil Drama School"})
    void realNamesAreAccepted(String name) {
        assertEquals(name, PatronName.clean(name));
    }

    @ParameterizedTest(name = "refused: [{0}]")
    @ValueSource(strings = {"@@@", "Sara!", "<script>", "Sara_Ali", "a@b.com", "#1 fan", "1234",
        "10B Class", "-Sara", "'Sara", "S", "Sara 😀", "Sara/Ali", "Sara;Ali"})
    void symbolsAndJunkAreRefused(String name) {
        assertThrows(InvalidNameException.class, () -> PatronName.clean(name));
    }

    @Test
    void blankAndMissingNamesAreRefused() {
        assertThrows(InvalidNameException.class, () -> PatronName.clean("   "));
        assertThrows(InvalidNameException.class, () -> PatronName.clean(null));
    }

    @Test
    void namesLongerThanFiftyCharactersAreRefused() {
        assertEquals(50, PatronName.clean("A".repeat(50)).length());
        assertThrows(InvalidNameException.class, () -> PatronName.clean("A".repeat(51)));
    }

    @Test
    void extraSpacesAreTidiedNotRefused() {
        assertEquals("Sara Ali", PatronName.clean("   Sara    Ali  "));
    }
}
