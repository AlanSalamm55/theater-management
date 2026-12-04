package theater.infrastructure;

/**
 * The membership office's old registry, as it really answers: codes, nulls and its own
 * failure. A local model of an external contract, not a network client.
 *
 * tier: "S" standard, "M" member, "G" group. status: "A" active, "X" lapsed.
 * lookup returns null when there is no row. Codes are exact and case-sensitive.
 */
@FunctionalInterface
public interface LegacyPatronRegistry {

    Row lookup(String code);

    record Row(String code, String name, String tier, String status) { }

    final class RegistryFailure extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public RegistryFailure(String message) {
            super(message);
        }
    }
}
