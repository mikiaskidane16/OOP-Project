package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import model.Event;
import service.DataStore;

class AdminPages {
    private final MainFrame frame;
    private final DataStore data;
    private final User user;

    AdminPages(MainFrame frame, DataStore data, User user) {
        this.frame = frame;
        this.data = data;
        this.user = user;
    }

    void allRegistrations() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Event", "Student", "Date"}, 0);
        for (Event e : data.events)
            e.registrations.forEach((id, day) ->
                    model.addRow(new Object[]{e.title, data.findUser(id).getName(), day}));
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        frame.show("All Registrations", new JScrollPane(table), null);
    }

    /** Students see their own payments; staff see all (organizers: their events). */
    void transactions() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Date", "Student", "Event", "Type", "Birr"}, 0);
        int total = 0;
        for (String[] t : data.transactions) {
            if (!user.canManageEvents() && !t[1].equals(user.getId())) continue;
            if (user instanceof Organizer && data.events.stream().noneMatch(
                    e -> e.title.equals(t[2]) && e.organizerId.equals(user.getId()))) continue;
            model.addRow((Object[]) t);
            total += Integer.parseInt(t[4]);
        }
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        frame.show("Transactions (simulated)", new JScrollPane(table),
                new JLabel((user.canManageEvents() ? "Net collected: " : "Net paid: ") + total + " birr",
                        SwingConstants.CENTER));
    }

    void students() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Department", "Year"}, 0);
        for (User u : data.users)
            if (u instanceof Student)
                model.addRow(new Object[]{u.getId(), u.getName(), u.email, u.department, u.year});
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        JPanel actions = new JPanel();
        actions.add(Ui.button("Delete Student", () -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a student first.");
            User u = data.findUser((String) table.getValueAt(row, 0));
            if (Ui.confirm(frame, "Delete " + u.getName() + "?")) {
                data.deleteStudent(u);
                students();
            }
        }));
        frame.show("Manage Students", new JScrollPane(table), actions);
    }

    void reports() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Event", "Registered", "Full %"}, 0);
        for (Event e : data.events)
            model.addRow(new Object[]{e.title, e.registrations.size(), 100 * e.registrations.size() / e.capacity});
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        frame.show("Reports (click a heading to sort)", new JScrollPane(table),
                new JLabel("Events: " + data.events.size(), SwingConstants.CENTER));
    }
}
