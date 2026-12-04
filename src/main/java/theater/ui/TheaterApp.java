package theater.ui;

import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Starts the box office.
 *
 *   java -jar target/theater-management.jar            the Swing window
 *   java -jar target/theater-management.jar --console  the scripted console journey
 *
 * The approval register is read from config/group-approvals.csv, or the path given
 * after --approvals.
 */
public final class TheaterApp {

    private TheaterApp() {
    }

    public static void main(String[] args) {
        Path approvals = Path.of(valueAfter(args, "--approvals", "config/group-approvals.csv"));
        if (Arrays.asList(args).contains("--console") || GraphicsEnvironment.isHeadless()) {
            ConsoleDemo.run(approvals);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
                // The default look and feel is fine.
            }
            ActivityLog log = new ActivityLog();
            CompositionRoot root = new CompositionRoot(Clock.systemDefaultZone(), approvals, log);
            new BoxOfficeFrame(root.service(), root.desk(), root.customers(), root.switches(), log).setVisible(true);
        });
    }

    private static String valueAfter(String[] args, String flag, String fallback) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(flag)) {
                return args[i + 1];
            }
        }
        return fallback;
    }
}
