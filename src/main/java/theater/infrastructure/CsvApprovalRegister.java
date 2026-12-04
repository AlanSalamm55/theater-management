package theater.infrastructure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import theater.domain.PatronId;
import theater.domain.PerformanceId;
import theater.domain.port.ApprovalRegister;
import theater.domain.port.ApprovalRegisterException;
import theater.domain.port.GroupApproval;

/**
 * CR-01 boundary: the group approval register is a CSV file the outreach office edits.
 *
 * Format, one approval per line, '#' starts a comment:
 *   patronId,performanceId,validUntil(yyyy-MM-dd),APPROVED|REVOKED
 *
 * The file is read on every lookup so an edit takes effect without a restart. A missing
 * file or any malformed line makes the whole register unreadable: a half-trusted file
 * must not approve a sale.
 */
public final class CsvApprovalRegister implements ApprovalRegister {

    private final Path file;

    public CsvApprovalRegister(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    @Override
    public Optional<GroupApproval> find(PatronId patron, PerformanceId performance) {
        Optional<GroupApproval> match = Optional.empty();
        for (GroupApproval approval : readAll()) {
            if (approval.patron().equals(patron) && approval.performance().equals(performance)) {
                match = Optional.of(approval);                // the last line for a pair wins
            }
        }
        return match;
    }

    private List<GroupApproval> readAll() {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ApprovalRegisterException("cannot read " + file.getFileName(), e);
        }
        return lines.stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .map(this::parse)
                .toList();
    }

    private GroupApproval parse(String line) {
        String[] f = line.split(",", -1);
        if (f.length != 4) {
            throw new ApprovalRegisterException("malformed line: " + line);
        }
        boolean revoked;
        switch (f[3].strip()) {
            case "APPROVED" -> revoked = false;
            case "REVOKED" -> revoked = true;
            default -> throw new ApprovalRegisterException("unknown status in line: " + line);
        }
        try {
            return new GroupApproval(PatronId.of(f[0]), PerformanceId.of(f[1]),
                    LocalDate.parse(f[2].strip()), revoked);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new ApprovalRegisterException("malformed line: " + line, e);
        }
    }
}
