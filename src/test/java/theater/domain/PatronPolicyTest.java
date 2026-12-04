package theater.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/** Strategy: one rule per category, swapped in by the composition root. */
class PatronPolicyTest {

    @ParameterizedTest(name = "standard: held {0} + asked {1} -> {2}")
    @CsvSource({"0,1,true", "0,6,true", "5,1,true", "0,7,false", "6,1,false", "0,0,false"})
    void standardPatronsMayHoldSixSeats(int held, int asked, boolean expected) {
        assertEquals(expected, SeatLimitPolicy.standard().permits(held, asked));
    }

    @ParameterizedTest(name = "member: held {0} + asked {1} -> {2}")
    @CsvSource({"0,10,true", "9,1,true", "0,11,false", "10,1,false"})
    void membersMayHoldTenSeats(int held, int asked, boolean expected) {
        assertEquals(expected, SeatLimitPolicy.member().permits(held, asked));
    }

    @ParameterizedTest(name = "group: held {0} + asked {1} -> {2}")
    @CsvSource({"0,1,true", "0,40,true", "0,41,false", "1,1,false", "0,0,false"})
    void groupsGetOneBlockOfFortySeats(int held, int asked, boolean expected) {
        assertEquals(expected, new GroupPolicy().permits(held, asked));
    }

    @Test
    void holdLengthsDifferByCategory() {
        assertEquals(Duration.ofMinutes(15), SeatLimitPolicy.standard().holdDuration());
        assertEquals(Duration.ofMinutes(30), SeatLimitPolicy.member().holdDuration());
        assertEquals(Duration.ofDays(1), new GroupPolicy().holdDuration());
    }

    static Stream<PatronPolicy> everyPolicy() {
        return Stream.of(SeatLimitPolicy.standard(), SeatLimitPolicy.member(), new GroupPolicy());
    }

    /** LSP: any policy may stand in for another. Bad input is a "no", never an exception. */
    @ParameterizedTest
    @MethodSource("everyPolicy")
    void everyPolicyAnswersNoToNonsenseInsteadOfThrowing(PatronPolicy policy) {
        assertFalse(policy.permits(-1, 1));
        assertFalse(policy.permits(0, -3));
        assertFalse(policy.permits(Integer.MAX_VALUE, 1));
        assertTrue(policy.permits(0, 1));
    }
}
