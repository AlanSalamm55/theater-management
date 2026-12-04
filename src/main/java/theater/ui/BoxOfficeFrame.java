package theater.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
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
import theater.application.CustomerDesk;
import theater.domain.Booking;
import theater.domain.BookingId;
import theater.domain.BookingStatus;
import theater.domain.BoxOfficeException;
import theater.domain.InvalidNameException;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.SeatHold;
import theater.domain.SeatId;
import theater.domain.SeatState;
import theater.domain.port.DirectoryException;

/**
 * The box office counter as a Swing window, laid out in the order the clerk works:
 * pick the show, pick the customer (or add a patron or a walk-in), click seats, Sell (or Reserve).
 *
 * Thin by design: every button calls one BoxOfficeService method and then redraws.
 * No rule lives here; the window only turns ids into names a person can read.
 * Clicking a taken seat shows who has it.
 */
final class BoxOfficeFrame extends JFrame {

    private static final Color FREE = new Color(0x3CB371);
    private static final Color PICKED = new Color(0x2E86DE);
    private static final Color HELD = new Color(0xF0A500);
    private static final Color SOLD = new Color(0xC0392B);
    private static final Color OUT = new Color(0x555555);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter SHOW_TIME =
            DateTimeFormatter.ofPattern("EEE d MMM, HH:mm").withZone(ZoneId.systemDefault());

    private final BoxOfficeService service;
    private final CustomerDesk desk;
    private final ActivityLog log;
    private final Map<PatronId, String> names = new HashMap<>();

    private final JComboBox<Performance> showBox = new JComboBox<>();
    private final JComboBox<String> customerBox = new JComboBox<>();
    private final JLabel customerInfo = new JLabel();
    private final JPanel seatGrid = new JPanel();
    private final Map<SeatId, JToggleButton> seatButtons = new LinkedHashMap<>();
    private final JLabel pickedLabel = new JLabel();
    private final JLabel freeCount = new JLabel();
    private final JLabel seatDetails = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();
    private final DefaultListModel<SeatHold> holdModel = new DefaultListModel<>();
    private final JList<SeatHold> holdList = new JList<>(holdModel);
    private final DefaultTableModel ticketModel =
            new DefaultTableModel(new Object[] {"Customer", "Show", "Seats", "Status", "Ref"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable ticketTable = new JTable(ticketModel);

    BoxOfficeFrame(BoxOfficeService service, CustomerDesk desk, List<PatronId> customers,
                   DemoSwitches switches, ActivityLog log) {
        super("Theater Box Office");
        this.service = service;
        this.desk = desk;
        this.log = log;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(topBar(customers), BorderLayout.NORTH);
        JSplitPane middle = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, seatPanel(), sidePanel());
        middle.setResizeWeight(0.6);
        add(middle, BorderLayout.CENTER);
        add(bottomBar(switches), BorderLayout.SOUTH);

        service.performances().forEach(showBox::addItem);
        showBox.addActionListener(e -> rebuildSeats());
        rebuildSeats();
        showCustomer();

        // Reservations run out on their own; redraw every two seconds so the picture never lies.
        new Timer(2000, e -> refresh()).start();
        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
        log.accept("Box office open. Pick a show, pick the customer (or Add patron / Walk-in), click seats, then Sell.");
    }

    // ---- layout ----

    private JPanel topBar(List<PatronId> customers) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.add(bold("Show:"));
        showBox.setRenderer((list, show, index, selected, focus) -> {
            JLabel label = new JLabel(show == null ? "" : show.title() + "  —  " + SHOW_TIME.format(show.window().start()));
            label.setOpaque(true);
            label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            return label;
        });
        bar.add(showBox);

        bar.add(bold("    Customer:"));
        customers.forEach(id -> customerBox.addItem(customerLine(id)));
        customerBox.setEditable(true);                 // or type any card number
        customerBox.setPrototypeDisplayValue("Erbil Drama School · GROUP · card P300   ");
        customerBox.setToolTipText("Pick a customer, or type their card number");
        customerBox.addActionListener(e -> showCustomer());
        bar.add(customerBox);
        bar.add(button("Add patron", this::addPatron));
        bar.add(button("Walk-in", this::addWalkIn));
        bar.add(customerInfo);
        return bar;
    }

    private JPanel seatPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Click the seats the customer wants  (click a red or amber seat to see who has it)"));
        JLabel stage = new JLabel("STAGE", SwingConstants.CENTER);
        stage.setFont(stage.getFont().deriveFont(Font.BOLD, 14f));
        stage.setOpaque(true);
        stage.setBackground(new Color(0xDDDDDD));
        panel.add(stage, BorderLayout.NORTH);
        panel.add(seatGrid, BorderLayout.CENTER);

        JPanel south = new JPanel(new GridLayout(0, 1));
        JPanel picked = new JPanel(new FlowLayout(FlowLayout.LEFT));
        picked.add(pickedLabel);
        picked.add(freeCount);
        south.add(picked);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton sell = button("Sell to customer", this::sellPicked);
        sell.setFont(sell.getFont().deriveFont(Font.BOLD, 14f));
        actions.add(sell);
        actions.add(button("Reserve (pay later)", this::reservePicked));
        actions.add(button("Clear picked seats", this::clearPicked));
        actions.add(button("Mark seat broken", this::markBroken));
        south.add(actions);
        south.add(legend());
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel legend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legend.add(swatch(FREE, "free"));
        legend.add(swatch(PICKED, "picked"));
        legend.add(swatch(HELD, "reserved, not paid"));
        legend.add(swatch(SOLD, "sold"));
        legend.add(swatch(OUT, "broken"));
        return legend;
    }

    private JPanel sidePanel() {
        JPanel side = new JPanel(new BorderLayout(4, 4));
        seatDetails.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Seat details"), BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        seatDetails.setText(html("Click any seat to see who has it."));
        side.add(seatDetails, BorderLayout.NORTH);

        holdList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        holdList.setCellRenderer((list, hold, index, selected, focus) -> {
            JLabel label = new JLabel(nameOf(hold.patron()) + "  ·  " + titleOf(hold.performance()) + "  ·  "
                    + seats(hold.seats()) + "  ·  " + minutesLeft(hold.expiresAt()));
            label.setOpaque(true);
            label.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            return label;
        });
        JPanel reservedTab = new JPanel(new BorderLayout());
        reservedTab.add(new JScrollPane(holdList), BorderLayout.CENTER);
        JPanel holdButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        holdButtons.add(button("Customer paid: sell", this::confirmReserved));
        holdButtons.add(button("Release seats", this::releaseReserved));
        reservedTab.add(holdButtons, BorderLayout.SOUTH);
        tabs.addTab("Reserved (not paid)", reservedTab);

        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel ticketsTab = new JPanel(new BorderLayout());
        ticketsTab.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        JPanel ticketButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ticketButtons.add(button("Customer arrived", () -> onTicket(service::checkIn, "checked in")));
        ticketButtons.add(button("Show over", () -> onTicket(service::complete, "completed")));
        ticketButtons.add(button("Cancel ticket", () -> onTicket(service::cancel, "cancelled, seats free again")));
        ticketsTab.add(ticketButtons, BorderLayout.SOUTH);
        tabs.addTab("Sold tickets", ticketsTab);

        side.add(tabs, BorderLayout.CENTER);
        return side;
    }

    private JPanel bottomBar(DemoSwitches switches) {
        JPanel bar = new JPanel(new BorderLayout());
        JPanel toggles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toggles.add(new JLabel("Demo switches:"));
        toggles.add(toggle("Group booking on (CR-01)", switches.groupBooking()));
        toggles.add(toggle("Notices fail", switches.noticeFailure()));
        toggles.add(toggle("Patron registry down", switches.registryOutage()));
        bar.add(toggles, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(log.area());
        scroll.setBorder(BorderFactory.createTitledBorder("What happened"));
        bar.add(scroll, BorderLayout.CENTER);
        return bar;
    }

    // ---- actions: one service call each ----

    private void sellPicked() {
        ConfirmationResult result = service.sell(currentShow(), requirePicked(), currentCustomer());
        Booking b = result.booking();
        log.accept("Sold " + seats(b.seats()) + " at " + titleOf(b.performance()) + " to " + nameOf(b.patron())
                + " (ref " + b.id() + ")" + (result.noticeDelivered() ? "" : ". Notice NOT sent, tell the customer."));
        if (!result.noticeDelivered()) {
            JOptionPane.showMessageDialog(this, result.message(), "Sold, but no notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Name + type; the dialog shows what the chosen type is allowed before the clerk confirms. */
    private void addPatron() {
        JTextField name = new JTextField(18);
        JComboBox<PatronCategory> type = new JComboBox<>(PatronCategory.values());
        JLabel privileges = new JLabel();
        Runnable describe = () -> {
            PatronCategory chosen = (PatronCategory) type.getSelectedItem();
            privileges.setText(html("<i>" + service.privilegesOf(chosen) + "</i>"
                    + (chosen == PatronCategory.GROUP
                    ? "<br>Can only buy once group booking is on and outreach has approved them." : "")));
        };
        type.addActionListener(e -> describe.run());
        describe.run();

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Type:"));
        form.add(type);
        form.add(privileges);
        // A refused name re-opens the dialog with what was typed, so the clerk can fix it.
        while (JOptionPane.showConfirmDialog(this, form, "Add patron",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                Patron patron = desk.addPatron(name.getText(), (PatronCategory) type.getSelectedItem());
                select(patron);
                log.accept("Added patron " + patron.name() + ": card " + patron.id() + ", "
                        + patron.category().name().toLowerCase() + " (" + service.privilegesOf(patron.category()) + ")");
                return;
            } catch (InvalidNameException badName) {
                JOptionPane.showMessageDialog(this, badName.getMessage(), "Check the name", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    /** Someone who just wants a ticket: one click, name optional, standard, their own W card. */
    private void addWalkIn() {
        JTextField name = new JTextField(18);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Name (optional, leave empty if they prefer):"));
        form.add(name);
        form.add(new JLabel(html("<i>Standard customer: " + service.privilegesOf(PatronCategory.STANDARD) + "</i>")));
        while (JOptionPane.showConfirmDialog(this, form, "Walk-in customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                Patron walkIn = desk.addWalkIn(name.getText());
                select(walkIn);
                log.accept("Walk-in " + walkIn.name() + ": card " + walkIn.id() + " (standard)");
                return;
            } catch (InvalidNameException badName) {
                JOptionPane.showMessageDialog(this, badName.getMessage(), "Check the name", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void select(Patron patron) {
        String line = customerLine(patron.id());
        customerBox.addItem(line);
        customerBox.setSelectedItem(line);
    }

    private void reservePicked() {
        SeatHold hold = service.hold(currentShow(), requirePicked(), currentCustomer());
        log.accept("Reserved " + seats(hold.seats()) + " for " + nameOf(hold.patron()) + " until "
                + TIME.format(hold.expiresAt()) + ". Not paid yet.");
        tabs.setSelectedIndex(0);
    }

    private void clearPicked() {
        seatButtons.values().forEach(b -> b.setSelected(false));
    }

    private void markBroken() {
        List<SeatId> picked = picked();
        if (picked.size() != 1) {
            throw new IllegalArgumentException("Pick exactly one free seat to mark as broken");
        }
        service.takeOutOfService(currentShow(), picked.get(0));
        log.accept("Seat " + picked.get(0) + " marked broken; it will not be sold");
    }

    private void confirmReserved() {
        SeatHold hold = requireHold("Select a reservation first");
        ConfirmationResult result = service.confirm(hold.id());
        log.accept("Paid: " + nameOf(hold.patron()) + " now owns " + seats(hold.seats()) + " (ref "
                + result.booking().id() + ")" + (result.noticeDelivered() ? "" : ". Notice NOT sent."));
        tabs.setSelectedIndex(1);
    }

    private void releaseReserved() {
        SeatHold hold = requireHold("Select a reservation to release");
        service.releaseHold(hold.id());
        log.accept("Released " + seats(hold.seats()) + " reserved for " + nameOf(hold.patron()));
    }

    private void onTicket(Consumer<BookingId> operation, String done) {
        int row = ticketTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Select a ticket in the list first");
        }
        BookingId id = (BookingId) ticketModel.getValueAt(row, 4);
        operation.accept(id);
        log.accept("Ticket " + id + " for " + ticketModel.getValueAt(row, 0) + ": " + done);
    }

    /** Every action goes through here, so every refusal is shown the same way. */
    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (BoxOfficeException | IllegalStateException | IllegalArgumentException | DirectoryException refused) {
            log.accept("Refused: " + refused.getMessage());
            JOptionPane.showMessageDialog(this, refused.getMessage(), "Not possible", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    // ---- seat clicks: pick a free seat, or show who has a taken one ----

    private void onSeatClicked(SeatId seat, JToggleButton button) {
        SeatState state = service.seatMap(currentShow()).get(seat);
        if (state != SeatState.FREE) {
            button.setSelected(false);
        }
        seatDetails.setText(html("<b>Seat " + seat + "</b> · " + titleOf(currentShow()) + "<br>" + whoHas(seat, state)));
        if (state == SeatState.SOLD) {
            service.bookingOn(currentShow(), seat).ifPresent(this::selectTicket);
        } else if (state == SeatState.HELD) {
            service.liveHoldOn(currentShow(), seat).ifPresent(h -> {
                tabs.setSelectedIndex(0);
                holdList.setSelectedValue(h, true);
            });
        }
        refresh();
    }

    private String whoHas(SeatId seat, SeatState state) {
        switch (state) {
            case SOLD:
                return service.bookingOn(currentShow(), seat)
                        .map(b -> "Sold to <b>" + nameOf(b.patron()) + "</b> (card " + b.patron() + ")<br>"
                                + statusText(b.status()) + " · ref " + b.id())
                        .orElse("Sold");
            case HELD:
                return service.liveHoldOn(currentShow(), seat)
                        .map(h -> "Reserved for <b>" + nameOf(h.patron()) + "</b> (card " + h.patron() + ")<br>"
                                + "Not paid yet · " + minutesLeft(h.expiresAt()))
                        .orElse("Reserved");
            case OUT_OF_SERVICE:
                return "Broken: not for sale";
            default:
                return "Free";
        }
    }

    private void selectTicket(Booking booking) {
        tabs.setSelectedIndex(1);
        for (int row = 0; row < ticketModel.getRowCount(); row++) {
            if (booking.id().equals(ticketModel.getValueAt(row, 4))) {
                ticketTable.setRowSelectionInterval(row, row);
                ticketTable.scrollRectToVisible(ticketTable.getCellRect(row, 0, true));
            }
        }
    }

    // ---- drawing ----

    private void rebuildSeats() {
        Performance show = (Performance) showBox.getSelectedItem();
        seatGrid.removeAll();
        seatButtons.clear();
        if (show == null) {
            return;
        }
        List<String> rows = show.seats().stream().map(s -> s.id().row()).distinct().toList();
        long perRow = show.seats().size() / Math.max(1, rows.size());
        seatGrid.setLayout(new GridLayout(rows.size(), (int) perRow + 1, 4, 4));
        String currentRow = null;
        for (var seat : show.seats()) {
            if (!seat.id().row().equals(currentRow)) {
                currentRow = seat.id().row();
                seatGrid.add(bold("Row " + currentRow));
            }
            JToggleButton button = new JToggleButton(String.valueOf(seat.id().number()));
            button.setUI(new BasicToggleButtonUI());          // so the background colour shows on every platform
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.addActionListener(e -> onSeatClicked(seat.id(), button));
            seatButtons.put(seat.id(), button);
            seatGrid.add(button);
        }
        seatGrid.revalidate();
        seatGrid.repaint();
        refresh();
    }

    private void refresh() {
        if (showBox.getSelectedItem() == null) {
            return;
        }
        Map<SeatId, SeatState> states = service.seatMap(currentShow());
        seatButtons.forEach((seat, button) -> {
            SeatState state = states.get(seat);
            if (state != SeatState.FREE && button.isSelected()) {
                button.setSelected(false);                      // a seat that stopped being free cannot stay picked
            }
            button.setBackground(colourOf(state, button.isSelected()));
            button.setToolTipText(html("<b>" + seat + "</b><br>" + whoHas(seat, state)));
        });
        List<SeatId> picked = picked();
        pickedLabel.setText(picked.isEmpty() ? "Picked: none" : "Picked: " + seats(picked) + "  (" + picked.size() + ")");
        freeCount.setText("     Free: " + service.freeSeats(currentShow()).size() + " of " + seatButtons.size());

        SeatHold selectedHold = holdList.getSelectedValue();
        holdModel.clear();
        service.liveHolds().forEach(holdModel::addElement);
        if (selectedHold != null) {
            holdList.setSelectedValue(selectedHold, false);
        }

        int selectedRow = ticketTable.getSelectedRow();
        ticketModel.setRowCount(0);
        for (Booking b : service.bookings()) {
            ticketModel.addRow(new Object[] {nameOf(b.patron()), titleOf(b.performance()), seats(b.seats()),
                    statusText(b.status()), b.id()});
        }
        if (selectedRow >= 0 && selectedRow < ticketModel.getRowCount()) {
            ticketTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void showCustomer() {
        PatronId id = currentCustomerOrNull();
        if (id == null) {
            customerInfo.setText("type a card number");
            return;
        }
        try {
            customerInfo.setText(service.patron(id)
                    .map(p -> "✓ " + p.name() + ", " + p.category().name().toLowerCase() + ": "
                            + service.privilegesOf(p.category()))
                    .orElse("✗ no active customer with card " + id));
        } catch (DirectoryException e) {
            customerInfo.setText("⚠ " + e.getMessage());
        }
    }

    // ---- turning ids into words ----

    private String customerLine(PatronId id) {
        try {
            return service.patron(id).map(p -> p.name() + " · " + p.category() + " · card " + id)
                    .orElse("Not active · card " + id);
        } catch (DirectoryException e) {
            return "Registry error · card " + id;
        }
    }

    private String nameOf(PatronId id) {
        String cached = names.get(id);
        if (cached != null) {
            return cached;
        }
        try {
            String name = service.patron(id).map(Patron::name).orElse("card " + id);
            names.put(id, name);
            return name;
        } catch (DirectoryException registryDown) {
            return "card " + id;                                // try again on the next redraw
        }
    }

    private String titleOf(PerformanceId id) {
        return service.performances().stream().filter(p -> p.id().equals(id))
                .map(Performance::title).findFirst().orElse(id.toString());
    }

    private static String statusText(BookingStatus status) {
        switch (status) {
            case CONFIRMED:
                return "Paid";
            case CHECKED_IN:
                return "Arrived (checked in)";
            case COMPLETED:
                return "Show over";
            default:
                return "Cancelled";
        }
    }

    private static String minutesLeft(Instant expiresAt) {
        long minutes = Math.max(0, Duration.between(Instant.now(), expiresAt).toMinutes());
        return minutes >= 120 ? "until " + TIME.format(expiresAt) : minutes + " min left";
    }

    private static String seats(List<SeatId> seats) {
        return seats.stream().map(SeatId::toString).collect(Collectors.joining(", "));
    }

    // ---- small helpers ----

    private PerformanceId currentShow() {
        return ((Performance) showBox.getSelectedItem()).id();
    }

    private PatronId currentCustomer() {
        PatronId id = currentCustomerOrNull();
        if (id == null) {
            throw new IllegalArgumentException("Pick a customer or type their card number first");
        }
        return id;
    }

    /** The list shows "Name · CATEGORY · card P100"; a typed entry is just the card number. */
    private PatronId currentCustomerOrNull() {
        Object item = customerBox.getEditor().getItem();
        String text = item == null ? "" : item.toString().strip();
        int card = text.lastIndexOf("card ");
        String code = card >= 0 ? text.substring(card + 5).strip() : text;
        return code.isEmpty() ? null : PatronId.of(code);
    }

    private List<SeatId> requirePicked() {
        List<SeatId> picked = picked();
        if (picked.isEmpty()) {
            throw new IllegalArgumentException("Click at least one green seat first");
        }
        return picked;
    }

    private SeatHold requireHold(String message) {
        SeatHold hold = holdList.getSelectedValue();
        if (hold == null) {
            throw new IllegalArgumentException(message);
        }
        return hold;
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

    private JCheckBox toggle(String text, Consumer<Boolean> sink) {
        JCheckBox box = new JCheckBox(text);
        box.addActionListener(e -> {
            sink.accept(box.isSelected());
            log.accept(text + ": " + (box.isSelected() ? "ON" : "OFF"));
            names.clear();
            showCustomer();
        });
        return box;
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> attempt(action));
        return button;
    }

    private static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }

    private static JLabel swatch(Color color, String text) {
        JLabel label = new JLabel("  " + text + "  ");
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        return label;
    }

    private static String html(String body) {
        return "<html>" + body + "</html>";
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
