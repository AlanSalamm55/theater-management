package theater.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import javax.swing.table.DefaultTableModel;
import theater.application.BoxOfficeService;
import theater.application.ConfirmationResult;
import theater.domain.Booking;
import theater.domain.BookingId;
import theater.domain.BoxOfficeException;
import theater.domain.PatronId;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.SeatHold;
import theater.domain.SeatId;
import theater.domain.SeatState;
import theater.domain.port.DirectoryException;

/**
 * The box office counter as a Swing window.
 *
 * Thin by design: every button calls one BoxOfficeService method and then redraws. No
 * rule lives here. If a rule seems to be needed in the GUI, it belongs in the domain.
 */
final class BoxOfficeFrame extends JFrame {

    private static final Color FREE = new Color(0x3CB371);
    private static final Color PICKED = new Color(0x2E86DE);
    private static final Color HELD = new Color(0xF0A500);
    private static final Color SOLD = new Color(0xC0392B);
    private static final Color OUT = new Color(0x555555);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

    private final BoxOfficeService service;
    private final ActivityLog log;

    private final JComboBox<Performance> performanceBox = new JComboBox<>();
    private final JTextField patronField = new JTextField("P100", 6);
    private final JPanel seatGrid = new JPanel();
    private final Map<SeatId, JToggleButton> seatButtons = new LinkedHashMap<>();
    private final JLabel freeCount = new JLabel();
    private final DefaultListModel<SeatHold> holdModel = new DefaultListModel<>();
    private final JList<SeatHold> holdList = new JList<>(holdModel);
    private final DefaultTableModel bookingModel =
            new DefaultTableModel(new Object[] {"Booking", "Patron", "Performance", "Seats", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable bookingTable = new JTable(bookingModel);

    BoxOfficeFrame(BoxOfficeService service, DemoSwitches switches, ActivityLog log) {
        super("Theater Box Office — SE506");
        this.service = service;
        this.log = log;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(topBar(), BorderLayout.NORTH);
        JSplitPane middle = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, seatPanel(), sidePanel());
        middle.setResizeWeight(0.6);
        add(middle, BorderLayout.CENTER);
        add(bottomBar(switches), BorderLayout.SOUTH);

        service.performances().forEach(performanceBox::addItem);
        performanceBox.addActionListener(e -> rebuildSeats());
        rebuildSeats();

        // Holds lapse on their own; redraw every two seconds so the picture never lies.
        new Timer(2000, e -> refresh()).start();
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        log.accept("Box office open. Patrons: P100 standard, P200 member, P300 group, P400 lapsed, P500 bad data.");
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.add(new JLabel("Performance:"));
        performanceBox.setRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value == null ? "" : value.title() + "  (" + value.id() + ", "
                    + TIME.format(value.window().start()) + ")");
            label.setOpaque(true);
            label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            return label;
        });
        bar.add(performanceBox);
        bar.add(new JLabel("   Patron id:"));
        patronField.setToolTipText("P100 standard, P200 member, P300 group, P400 lapsed, P500 bad data");
        bar.add(patronField);
        bar.add(freeCount);
        return bar;
    }

    private JPanel seatPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Seats (click free seats to pick them)"));
        JLabel stage = new JLabel("STAGE", SwingConstants.CENTER);
        stage.setFont(stage.getFont().deriveFont(Font.BOLD, 14f));
        stage.setOpaque(true);
        stage.setBackground(new Color(0xDDDDDD));
        panel.add(stage, BorderLayout.NORTH);
        panel.add(seatGrid, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(button("Hold picked seats", this::holdPicked));
        buttons.add(button("Take picked seat out of service", this::takeOutOfService));
        actions.add(buttons);
        actions.add(legend());
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel legend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legend.add(swatch(FREE, "free"));
        legend.add(swatch(PICKED, "picked"));
        legend.add(swatch(HELD, "held"));
        legend.add(swatch(SOLD, "sold"));
        legend.add(swatch(OUT, "out of service"));
        return legend;
    }

    private JLabel swatch(Color color, String text) {
        JLabel label = new JLabel("  " + text + "  ");
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        return label;
    }

    private JTabbedPane sidePanel() {
        JTabbedPane tabs = new JTabbedPane();

        holdList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        holdList.setCellRenderer((list, hold, index, selected, focus) -> {
            JLabel label = new JLabel(hold.id() + "  " + hold.patron() + "  " + hold.performance() + "  "
                    + hold.seats() + "  until " + TIME.format(hold.expiresAt()));
            label.setOpaque(true);
            label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            return label;
        });
        JPanel holdsTab = new JPanel(new BorderLayout());
        holdsTab.add(new JScrollPane(holdList), BorderLayout.CENTER);
        JPanel holdButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        holdButtons.add(button("Confirm hold", this::confirmHold));
        holdButtons.add(button("Release hold", this::releaseHold));
        holdsTab.add(holdButtons, BorderLayout.SOUTH);
        tabs.addTab("Holds", holdsTab);

        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel bookingsTab = new JPanel(new BorderLayout());
        bookingsTab.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        JPanel bookingButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bookingButtons.add(button("Check in", () -> onBooking(service::checkIn, "Checked in")));
        bookingButtons.add(button("Complete", () -> onBooking(service::complete, "Completed")));
        bookingButtons.add(button("Cancel", () -> onBooking(service::cancel, "Cancelled")));
        bookingsTab.add(bookingButtons, BorderLayout.SOUTH);
        tabs.addTab("Bookings", bookingsTab);
        return tabs;
    }

    private JPanel bottomBar(DemoSwitches switches) {
        JPanel bar = new JPanel(new BorderLayout());
        JPanel toggles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toggles.add(toggle("CR-01 group booking (group.booking.enabled)", switches.groupBooking()));
        toggles.add(toggle("Simulate notice failure", switches.noticeFailure()));
        toggles.add(toggle("Simulate registry outage", switches.registryOutage()));
        bar.add(toggles, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(log.area());
        scroll.setBorder(BorderFactory.createTitledBorder("Activity"));
        bar.add(scroll, BorderLayout.CENTER);
        return bar;
    }

    private JCheckBox toggle(String text, Consumer<Boolean> sink) {
        JCheckBox box = new JCheckBox(text);
        box.addActionListener(e -> {
            sink.accept(box.isSelected());
            log.accept(text + ": " + (box.isSelected() ? "ON" : "OFF"));
        });
        return box;
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> attempt(action));
        return button;
    }

    /** Every action goes through here, so every refusal is shown the same way. */
    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (BoxOfficeException | IllegalStateException | IllegalArgumentException | DirectoryException refused) {
            log.accept("Refused: " + refused.getMessage());
            JOptionPane.showMessageDialog(this, refused.getMessage(), "Refused", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    // ---- actions: one service call each ----

    private void holdPicked() {
        List<SeatId> picked = picked();
        if (picked.isEmpty()) {
            throw new IllegalArgumentException("Pick at least one free seat first");
        }
        SeatHold hold = service.hold(currentPerformance(), picked, PatronId.of(patronField.getText()));
        log.accept("Held " + hold.seats() + " for " + hold.patron() + " as " + hold.id()
                + " until " + TIME.format(hold.expiresAt()));
    }

    private void takeOutOfService() {
        List<SeatId> picked = picked();
        if (picked.size() != 1) {
            throw new IllegalArgumentException("Pick exactly one seat to take out of service");
        }
        service.takeOutOfService(currentPerformance(), picked.get(0));
        log.accept("Seat " + picked.get(0) + " taken out of service");
    }

    private void confirmHold() {
        SeatHold hold = holdList.getSelectedValue();
        if (hold == null) {
            throw new IllegalArgumentException("Select a hold to confirm");
        }
        ConfirmationResult result = service.confirm(hold.id());
        log.accept(result.message());
    }

    private void releaseHold() {
        SeatHold hold = holdList.getSelectedValue();
        if (hold == null) {
            throw new IllegalArgumentException("Select a hold to release");
        }
        service.releaseHold(hold.id());
        log.accept("Released " + hold.id());
    }

    private void onBooking(Consumer<BookingId> operation, String done) {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Select a booking first");
        }
        BookingId id = (BookingId) bookingModel.getValueAt(row, 0);
        operation.accept(id);
        log.accept(done + " " + id);
    }

    // ---- drawing ----

    private PerformanceId currentPerformance() {
        return ((Performance) performanceBox.getSelectedItem()).id();
    }

    private List<SeatId> picked() {
        List<SeatId> picked = new ArrayList<>();
        seatButtons.forEach((seat, button) -> {
            if (button.isSelected()) {
                picked.add(seat);
            }
        });
        return picked;
    }

    private void rebuildSeats() {
        Performance performance = (Performance) performanceBox.getSelectedItem();
        seatGrid.removeAll();
        seatButtons.clear();
        if (performance == null) {
            return;
        }
        long rows = performance.seats().stream().map(s -> s.id().row()).distinct().count();
        seatGrid.setLayout(new GridLayout((int) rows, 0, 4, 4));
        performance.seats().forEach(seat -> {
            JToggleButton button = new JToggleButton(seat.id().toString());
            button.setUI(new BasicToggleButtonUI());          // so the background colour shows on every platform
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.addActionListener(e -> refresh());
            seatButtons.put(seat.id(), button);
            seatGrid.add(button);
        });
        seatGrid.revalidate();
        refresh();
    }

    private void refresh() {
        if (performanceBox.getSelectedItem() == null) {
            return;
        }
        Map<SeatId, SeatState> states = service.seatMap(currentPerformance());
        seatButtons.forEach((seat, button) -> {
            SeatState state = states.get(seat);
            if (state != SeatState.FREE && button.isSelected()) {
                button.setSelected(false);                      // a seat that stopped being free cannot stay picked
            }
            button.setBackground(colourOf(state, button.isSelected()));
            button.setToolTipText(seat + ": " + state);
        });
        freeCount.setText("   Free now: " + service.freeSeats(currentPerformance()).size());

        SeatHold selectedHold = holdList.getSelectedValue();
        holdModel.clear();
        service.liveHolds().forEach(holdModel::addElement);
        if (selectedHold != null) {
            holdList.setSelectedValue(selectedHold, false);
        }

        int selectedRow = bookingTable.getSelectedRow();
        bookingModel.setRowCount(0);
        for (Booking b : service.bookings()) {
            bookingModel.addRow(new Object[] {b.id(), b.patron(), b.performance(), b.seats(), b.status()});
        }
        if (selectedRow >= 0 && selectedRow < bookingModel.getRowCount()) {
            bookingTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private static Color colourOf(SeatState state, boolean picked) {
        switch (state) {
            case HELD:
                return HELD;
            case SOLD:
                return SOLD;
            case OUT_OF_SERVICE:
                return OUT;
            default:
                return picked ? PICKED : FREE;
        }
    }
}
