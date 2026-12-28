package campusevent;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Window version of the menu. It uses the same classes as Main. */
public class CampusGUI {
    private final EventManager events = new EventManager();
    private final RegistrationManager registrations = new RegistrationManager();
    private final AttendanceManager attendance = new AttendanceManager();
    private final ReportManager reports = new ReportManager();
    private final FileStorage storage = new FileStorage("events.tsv");

    private final JTextArea output = new JTextArea(7, 70);
    private final JPanel fields = new JPanel(new GridLayout(0, 4, 6, 6));
    private final JFrame frame = new JFrame("Campus Event Management System");

    private final JTextField eventId = field("Event ID");
    private final JTextField title = field("Title");
    private final JTextField date = field("Date (YYYY-MM-DD)");
    private final JTextField location = field("Location");
    private final JTextField capacity = field("Capacity");
    private final JTextField studentId = field("Student ID");
    private final JTextField name = field("Student name");
    private final JTextField email = field("Email");

    private final JTextField search = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Date", "Location", "Seats"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private static final java.awt.Color BLUE = new java.awt.Color(30, 77, 140);

    private interface Action { String run() throws Exception; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CampusGUI().show());
    }

    private void show() {
        try {
            storage.load(events);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not load saved data: " + e.getMessage());
            return;
        }

        JPanel buttons = new JPanel();
        button(buttons, "Create Event", this::create);
        button(buttons, "Register", this::register);
        button(buttons, "Cancel", () ->
                registrations.cancel(studentId.getText().trim(), pick()) ? "Cancelled." : "Not found.");
        button(buttons, "Check In", () ->
                attendance.checkIn(pick(), studentId.getText().trim()) ? "Checked in."
                        : "Not registered, or already checked in.");
        button(buttons, "Report", () -> {
            reports.export(events.getAllEvents(), "report.txt");
            return reports.summary(events.getAllEvents());
        });

        fields.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        JPanel top = new JPanel(new BorderLayout());
        JLabel header = new JLabel("Campus Event Management System", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(BLUE);
        header.setForeground(java.awt.Color.WHITE);
        header.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        header.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        top.add(header, BorderLayout.NORTH);
        top.add(fields, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        frame.add(top, BorderLayout.NORTH);
        JPanel searchBar = new JPanel();
        searchBar.add(new JLabel("Search by title:"));
        searchBar.add(search);
        button(searchBar, "Search", () -> events.search(search.getText().trim()).size() + " event(s) found.");
        button(searchBar, "Show All", () -> { search.setText(""); return "Showing all events."; });

        table.setRowHeight(28);
        table.setSelectionBackground(new java.awt.Color(200, 222, 255));
        table.setSelectionForeground(java.awt.Color.BLACK);
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(change -> {
            int row = table.getSelectedRow();
            if (row >= 0) eventId.setText((String) model.getValueAt(row, 0));
        });
        JScrollPane list = new JScrollPane(table);
        list.setPreferredSize(new java.awt.Dimension(760, 180));

        JPanel middle = new JPanel(new BorderLayout());
        middle.add(searchBar, BorderLayout.NORTH);
        middle.add(list, BorderLayout.CENTER);
        frame.add(middle, BorderLayout.CENTER);
        frame.add(new JScrollPane(output), BorderLayout.SOUTH);
        refresh("Welcome!");
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private JTextField field(String label) {
        JTextField box = new JTextField(12);
        fields.add(new JLabel(label));
        fields.add(box);
        return box;
    }

    private void button(JPanel panel, String text, Action action) {
        JButton b = new JButton(text);
        b.addActionListener(click -> {
            try {
                String message = action.run();
                storage.save(events.getAllEvents());
                refresh(message);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(BLUE);
        b.setForeground(java.awt.Color.WHITE);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panel.add(b);
    }

    private void refresh(String message) {
        model.setRowCount(0);
        String keyword = search.getText().trim().toLowerCase();
        for (Event e : events.sortedByDate()) {
            if (e.getTitle().toLowerCase().contains(keyword)) {
                model.addRow(new Object[]{e.getEventId(), e.getTitle(), e.getDate(), e.getLocation(),
                        e.getRegisteredCount() + "/" + e.getMaxCapacity()});
            }
        }
        output.setText(message);
    }

    private Event pick() {
        Event e = events.findEventById(eventId.getText().trim());
        if (e == null) throw new IllegalArgumentException("No event with that ID.");
        return e;
    }

    private String create() {
        String id = eventId.getText().trim();
        String name = title.getText().trim();
        if (id.isEmpty() || name.isEmpty())
            throw new IllegalArgumentException("Event ID and title are required.");
        int seats;
        String day;
        try {
            day = LocalDate.parse(date.getText().trim()).toString();
            seats = Integer.parseInt(capacity.getText().trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Use a date like 2027-02-01 and a whole number for capacity.");
        }
        if (seats < 1) throw new IllegalArgumentException("Capacity must be at least 1.");
        events.createEvent(new Event(id, name, day, location.getText().trim(), seats));
        return "Event created.";
    }

    private String register() {
        Event e = pick();
        if (studentId.getText().isBlank() || name.getText().isBlank()
                || !User.isValidEmail(email.getText().trim()))
            throw new IllegalArgumentException("Enter a student ID, name and valid email.");
        Student s = new Student(studentId.getText().trim(), name.getText().trim(), email.getText().trim());
        return registrations.registerOrWaitlist(s, e) ? "Registered." : "Event full: added to waitlist.";
    }
}
