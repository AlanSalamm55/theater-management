package theater.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** The GUI's running log. Notices, audit lines and refusals all land here, newest last. */
final class ActivityLog implements Consumer<String> {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextArea area = new JTextArea(7, 80);

    ActivityLog() {
        area.setEditable(false);
        area.setLineWrap(true);
    }

    JTextArea area() {
        return area;
    }

    @Override
    public void accept(String line) {
        String stamped = LocalTime.now().format(TIME) + "  " + line + "\n";
        SwingUtilities.invokeLater(() -> {
            area.append(stamped);
            area.setCaretPosition(area.getDocument().getLength());
        });
    }
}
