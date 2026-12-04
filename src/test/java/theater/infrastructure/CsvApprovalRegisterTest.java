package theater.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import theater.domain.PatronId;
import theater.domain.PerformanceId;
import theater.domain.port.ApprovalRegisterException;
import theater.domain.port.GroupApproval;

/**
 * Boundary contract tests: a real file on disk, not a mock. The point is to prove our
 * reading of the format, and a mock would only repeat our assumptions back to us.
 */
class CsvApprovalRegisterTest {

    private static final PatronId SCHOOL = PatronId.of("P300");
    private static final PerformanceId HAMLET = PerformanceId.of("HAMLET-1218");

    @TempDir
    Path dir;

    private CsvApprovalRegister registerWith(String content) throws IOException {
        Path file = dir.resolve("approvals.csv");
        Files.writeString(file, content);
        return new CsvApprovalRegister(file);
    }

    @Test
    void readsAValidApproval() throws IOException {
        GroupApproval approval = registerWith("P300,HAMLET-1218,2026-12-31,APPROVED\n")
                .find(SCHOOL, HAMLET).orElseThrow();

        assertEquals(LocalDate.of(2026, 12, 31), approval.validUntil());
        assertTrue(approval.isLiveOn(LocalDate.of(2026, 12, 31)));
    }

    @Test
    void anExpiredApprovalIsReadButIsNotLive() throws IOException {
        GroupApproval approval = registerWith("P300,HAMLET-1218,2026-12-01,APPROVED\n")
                .find(SCHOOL, HAMLET).orElseThrow();

        assertFalse(approval.isLiveOn(LocalDate.of(2026, 12, 5)));
    }

    @Test
    void aRevokedApprovalIsReadButIsNotLive() throws IOException {
        GroupApproval approval = registerWith("P300,HAMLET-1218,2026-12-31,REVOKED\n")
                .find(SCHOOL, HAMLET).orElseThrow();

        assertFalse(approval.isLiveOn(LocalDate.of(2026, 12, 5)));
    }

    @Test
    void commentsBlankLinesAndOtherPairsAreIgnored() throws IOException {
        CsvApprovalRegister register = registerWith("""
                # header comment

                P300,MACBETH-1219,2026-12-31,APPROVED
                """);

        assertTrue(register.find(SCHOOL, HAMLET).isEmpty());
    }

    @Test
    void theLastLineForAPairWins() throws IOException {
        CsvApprovalRegister register = registerWith("""
                P300,HAMLET-1218,2026-12-31,APPROVED
                P300,HAMLET-1218,2026-12-31,REVOKED
                """);

        assertTrue(register.find(SCHOOL, HAMLET).orElseThrow().revoked());
    }

    @Test
    void aMissingFileIsAFailureNotAnEmptyRegister() {
        CsvApprovalRegister register = new CsvApprovalRegister(dir.resolve("nope.csv"));

        assertThrows(ApprovalRegisterException.class, () -> register.find(SCHOOL, HAMLET));
    }

    @Test
    void aLineWithTheWrongNumberOfFieldsFailsTheWholeFile() throws IOException {
        CsvApprovalRegister register = registerWith("""
                P300,HAMLET-1218,2026-12-31,APPROVED
                P301,banana
                """);

        assertThrows(ApprovalRegisterException.class, () -> register.find(SCHOOL, HAMLET));
    }

    @Test
    void aBadDateFailsTheWholeFile() throws IOException {
        CsvApprovalRegister register = registerWith("P300,HAMLET-1218,31/12/2026,APPROVED\n");

        assertThrows(ApprovalRegisterException.class, () -> register.find(SCHOOL, HAMLET));
    }

    @Test
    void anUnknownStatusFailsTheWholeFile() throws IOException {
        CsvApprovalRegister register = registerWith("P300,HAMLET-1218,2026-12-31,MAYBE\n");

        assertThrows(ApprovalRegisterException.class, () -> register.find(SCHOOL, HAMLET));
    }

    @Test
    void aDirectoryInPlaceOfTheFileIsAFailure() {
        CsvApprovalRegister register = new CsvApprovalRegister(dir);

        assertThrows(ApprovalRegisterException.class, () -> register.find(SCHOOL, HAMLET));
    }

    @Test
    void anEditTakesEffectWithoutARestart() throws IOException {
        CsvApprovalRegister register = registerWith("P300,HAMLET-1218,2026-12-31,APPROVED\n");
        assertFalse(register.find(SCHOOL, HAMLET).orElseThrow().revoked());

        Files.writeString(dir.resolve("approvals.csv"), "P300,HAMLET-1218,2026-12-31,REVOKED\n");

        assertTrue(register.find(SCHOOL, HAMLET).orElseThrow().revoked());
    }
}
