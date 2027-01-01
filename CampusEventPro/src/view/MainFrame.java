package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import model.Event;
import java.util.ArrayList;
import service.DataStore;

/** Sidebar on the left, the selected page on the right. */
public class MainFrame extends JFrame {
    private static final String[] CATEGORIES =
            {"Academic", "Technology", "Sports", "Cultural", "Entertainment", "Workshops", "Social"};
    private final DataStore data;
    private final User user;
    private final JPanel page = new JPanel(new BorderLayout());

    public MainFrame(DataStore data, User user) {
        super("Campus Event Management System");
        this.data = data;
        this.user = user;
        JPanel side = new JPanel(new GridLayout(0, 1, 0, 8));
        side.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        side.add(Ui.button("Dashboard", this::dashboard));
        side.add(Ui.button("Browse Events", () -> events("Browse Events")));
        if (user.canManageEvents()) side.add(Ui.button("Manage Events", () -> events("Manage Events")));
        else side.add(Ui.button("My Registrations", () -> events("My Registrations")));
        if (user instanceof Admin) {
            side.add(Ui.button("Students", () -> new AdminPages(this, data, user).students()));
            side.add(Ui.button("Registrations", () -> new AdminPages(this, data, user).allRegistrations()));
            side.add(Ui.button("Reports", () -> new AdminPages(this, data, user).reports()));
        }
        side.add(Ui.button("Transactions", () -> new AdminPages(this, data, user).transactions()));
        side.add(Ui.button("Notifications", () -> new AccountPages(this, data, user).notifications()));
        side.add(Ui.button("Profile", () -> new AccountPages(this, data, user).profile()));
        side.add(Ui.button("Change Password", () -> new AccountPages(this, data, user).changePassword()));
        side.add(Ui.button("Logout", () -> {
            new LoginFrame(data);
            dispose();
        }));
        JPanel left = new JPanel(new BorderLayout());
        left.add(side, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(page);
        dashboard();
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    void show(String title, JComponent body, JComponent bottom) {
        page.removeAll();
        page.add(Ui.title(title), BorderLayout.NORTH);
        page.add(body);
        if (bottom != null) page.add(bottom, BorderLayout.SOUTH);
        page.revalidate();
        page.repaint();
    }

    /** Dashboard with cards, quick buttons and event lists. */
    private void dashboard() {
        int mine = 0, total = 0, upcoming = 0;
        long students = data.users.stream().filter(u -> u instanceof Student).count();
        String today = java.time.LocalDate.now().toString();
        for (Event e : data.events) {
            total += e.registrations.size();
            if (e.registrations.containsKey(user.getId())) mine++;
            if (e.date.compareTo(today) >= 0) upcoming++;
        }
        JPanel cards = new JPanel(new GridLayout(1, 0, 10, 0));
        cards.add(card("Total events", data.events.size()));
        cards.add(card("Upcoming", upcoming));
        if (user.canManageEvents()) {
            cards.add(card("Registrations", total));
            cards.add(card("Students", students));
        } else {
            cards.add(card("My registrations", mine));
        }
        ArrayList<Event> popular = new ArrayList<>(data.events);
        popular.sort((x, y) -> y.registrations.size() - x.registrations.size());
        ArrayList<Event> soon = new ArrayList<>(data.events);
        soon.removeIf(e -> e.date.compareTo(today) < 0);
        soon.sort((x, y) -> x.date.compareTo(y.date));
        ArrayList<Event> recent = new ArrayList<>(data.events);
        java.util.Collections.reverse(recent);
        JPanel lists = new JPanel(new GridLayout(1, 0, 10, 0));
        lists.add(list("Featured", popular));
        lists.add(list("Upcoming", soon));
        lists.add(list("Recently added", recent));

        JPanel quick = new JPanel();
        quick.add(Ui.button("Browse Events", () -> events("Browse Events")));
        String second = user.canManageEvents() ? "Manage Events" : "My Registrations";
        quick.add(Ui.button(second, () -> events(second)));
        quick.add(Ui.button("Notifications", () -> new AccountPages(this, data, user).notifications()));

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        body.add(cards, BorderLayout.NORTH);
        body.add(lists);
        show("Welcome, " + user.getName(), body, quick);
    }

    private JLabel card(String text, long value) {
        JLabel card = new JLabel("<html><center><font size=7>" + value + "</font><br>" + text
                + "</center></html>", SwingConstants.CENTER);
        card.setOpaque(true);
        card.setBackground(Ui.BLUE);
        card.setForeground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        return card;
    }

    private JScrollPane list(String title, java.util.List<Event> events) {
        DefaultListModel<String> model = new DefaultListModel<>();
        java.util.List<Event> shown = events.subList(0, Math.min(4, events.size()));
        for (Event e : shown) model.addElement(e.title + " (" + e.date + ")");
        JList<String> list = new JList<>(model);
        list.addListSelectionListener(change -> {
            int i = list.getSelectedIndex();
            if (change.getValueIsAdjusting() || i < 0) return;
            try {
                details(shown.get(i));
                dashboard();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        JScrollPane pane = new JScrollPane(list);
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private void events(String mode) {
        boolean manage = mode.equals("Manage Events");
        boolean mine = mode.equals("My Registrations");
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Title", "Category", "Date", "Location", "Seats", "Price", "Status", "Image"}, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 8 ? Icon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        JTextField search = new JTextField(14);
        JComboBox<String> filter = new JComboBox<>(CATEGORIES);
        filter.insertItemAt("All", 0);
        filter.setSelectedIndex(0);
        Runnable fill = () -> {
            model.setRowCount(0);
            for (Event e : data.events) {
                if (mine && !e.registrations.containsKey(user.getId()) && !e.waitlist.contains(user.getId())) continue;
                if (user instanceof Organizer && manage && !e.organizerId.equals(user.getId())) continue;
                if (!e.title.toLowerCase().contains(search.getText().trim().toLowerCase())) continue;
                if (filter.getSelectedIndex() > 0 && !e.category.equals(filter.getSelectedItem())) continue;
                model.addRow(new Object[]{e.id, e.title, e.category, e.date, e.location, e.seats(),
                        e.price == 0 ? "Free" : e.price + " birr", status(e),
                        Ui.picture(e.category, 40, 22)});
            }
        };
        fill.run();
        filter.addActionListener(a -> fill.run());

        JPanel top = new JPanel();
        top.add(new JLabel("Title:"));
        top.add(search);
        top.add(Ui.button("Search", fill::run));
        top.add(filter);
        JPanel body = new JPanel(new BorderLayout());
        body.add(top, BorderLayout.NORTH);
        body.add(new JScrollPane(table));

        JPanel actions = new JPanel();
        actions.add(Ui.button("Details", () -> { details(selected(table)); fill.run(); }));
        if (manage) {
            actions.add(Ui.button("New", () -> { form(null); fill.run(); }));
            actions.add(Ui.button("Edit", () -> { form(selected(table)); fill.run(); }));
            actions.add(Ui.button("Delete", () -> {
                Event e = selected(table);
                if (Ui.confirm(this, "Delete " + e.title + "?")) {
                    data.deleteEvent(e);
                    fill.run();
                }
            }));
            actions.add(Ui.button("Attendees", () -> {
                attendees(selected(table));
            }));
        } else if (mine) {
            actions.add(Ui.button("Cancel Registration", () -> {
                Event e = selected(table);
                if (Ui.confirm(this, "Cancel your place at " + e.title + "?")) {
                    data.cancel(e, user.getId());
                    fill.run();
                }
            }));
        } else if (user instanceof Student) {
            actions.add(Ui.button("Register", () -> {
                Event e = selected(table);
                join(e);
                fill.run();
            }));
        }
        show(mode, body, actions);
    }

    private Event selected(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select an event first.");
        return data.findEvent((String) table.getValueAt(row, 0));
    }

    private void form(Event old) throws Exception {
        JTextField title = new JTextField(old == null ? "" : old.title);
        JTextField date = new JTextField(old == null ? "" : old.date);
        JTextField location = new JTextField(old == null ? "" : old.location);
        JTextField capacity = new JTextField(old == null ? "" : "" + old.capacity);
        JTextField time = new JTextField(old == null ? "09:00" : old.time);
        JTextField about = new JTextField(old == null ? "" : old.description);
        JTextField price = new JTextField(old == null ? "0" : "" + old.price);
        JTextField fee = new JTextField(old == null ? "0" : "" + old.priorityFee);
        JComboBox<String> category = new JComboBox<>(CATEGORIES);
        if (old != null) category.setSelectedItem(old.category);
        Object[] fields = {"Title", title, "Category", category, "Date (YYYY-MM-DD)", date,
                "Time (HH:MM)", time,
                "Location", location, "Capacity", capacity, "Description", about,
                "Price in birr (0 = free)", price, "Priority fee in birr", fee};
        if (JOptionPane.showConfirmDialog(this, fields, "Event",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            data.checkPrice(old, price.getText().trim(), fee.getText().trim());
            data.saveEvent(old, title.getText().trim(), (String) category.getSelectedItem(),
                    date.getText().trim(), location.getText().trim(), capacity.getText().trim(), time.getText().trim(), about.getText().trim(), user);
            Event saved = old != null ? old : data.events.get(data.events.size() - 1);
            data.setPrice(saved, price.getText().trim(), fee.getText().trim());
        }
    }


    private void details(Event e) throws Exception {
        User host = data.findUser(e.organizerId);
        boolean joined = e.registrations.containsKey(user.getId())
                && !Event.PENDING.equals(e.registrations.get(user.getId()));
        String text = e.title + "\n" + e.description + "\n\nCategory: " + e.category
                + "\nDate: " + e.date + " at " + e.time + "\nLocation: " + e.location
                + "\nOrganizer: " + (host == null ? "-" : host.getName())
                + "\nMaximum: " + e.capacity + "\nAvailable seats: " + (e.capacity - e.registrations.size())
                + "\nPrice: " + (e.price == 0 ? "Free" : e.price + " birr (priority fee " + e.priorityFee + ")")
                + "\nStatus: " + status(e);
        Object[] choices = user instanceof Student && !joined
                ? new Object[]{"Register for Event", "Close"} : new Object[]{"Close"};
        int picked = JOptionPane.showOptionDialog(this, text, "Event Details", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, Ui.picture(e.category, 120, 80), choices, "Close");
        if (picked == 0 && choices.length == 2) join(e);
    }

    private String status(Event e) {
        String id = user.getId();
        if (Event.PENDING.equals(e.registrations.get(id))) return "Pay to confirm";
        if (e.registrations.containsKey(id)) return "Registered";
        if (e.waitlist.contains(id)) return "Waitlist #" + (e.waitlist.indexOf(id) + 1);
        return e.isFull() ? "Full" : "Open";
    }

    /** Registration with the payment step and the waitlist. */
    private void join(Event e) throws Exception {
        String id = user.getId();
        boolean pending = Event.PENDING.equals(e.registrations.get(id));
        if (pending || (!e.isFull() && !e.registrations.containsKey(id))) {
            String question = e.price == 0 ? "Register for " + e.title + "?"
                    : "Pay " + e.price + " birr (simulated) for " + e.title + "?";
            if (!Ui.confirm(this, question)) return;
            data.register(e, user);
            JOptionPane.showMessageDialog(this, "You are registered!");
        } else if (e.registrations.containsKey(id)) {
            throw new IllegalArgumentException("Already registered.");
        } else if (e.price == 0) {
            if (Ui.confirm(this, "The event is full. Join the waitlist?")) data.joinWaitlist(e, user);
        } else {
            boolean waiting = e.waitlist.contains(id);
            Object[] choices = {"Pay priority: " + (e.price + e.priorityFee) + " birr",
                    waiting ? "Keep waiting" : "Join waitlist (free)", "Close"};
            int picked = JOptionPane.showOptionDialog(this, "The event is full.", "Waitlist",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, "Close");
            if (picked == 0) {
                data.payPriority(e, user);
                JOptionPane.showMessageDialog(this, "Priority paid. You are registered!");
            } else if (picked == 1 && !waiting) {
                data.joinWaitlist(e, user);
            }
        }
    }

    private void attendees(Event e) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Student ID", "Name", "Registered on"}, 0);
        JTextField search = new JTextField(14);
        Runnable fill = () -> {
            model.setRowCount(0);
            e.registrations.forEach((id, day) -> {
                String name = data.findUser(id).getName();
                if ((id + " " + name).toLowerCase().contains(search.getText().trim().toLowerCase()))
                    model.addRow(new Object[]{id, name, day});
            });
        };
        fill.run();
        JPanel bar = new JPanel();
        bar.add(search);
        bar.add(Ui.button("Search", fill::run));
        JPanel body = new JPanel(new BorderLayout());
        body.add(bar, BorderLayout.NORTH);
        body.add(new JScrollPane(new JTable(model)));
        show("Attendees: " + e.title + " (" + e.registrations.size() + ")", body, null);
    }





}
