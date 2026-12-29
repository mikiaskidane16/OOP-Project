package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import model.Event;
import service.DataStore;

class AccountPages {
    private final MainFrame frame;
    private final DataStore data;
    private final User user;

    AccountPages(MainFrame frame, DataStore data, User user) {
        this.frame = frame;
        this.data = data;
        this.user = user;
    }

    void notifications() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        for (int i = data.notices.size() - 1; i >= 0; i--) {
            String[] p = data.notices.get(i).split("\u0001");
            if (p.length == 1) area.append(p[0] + "\n");
            else if (p[0].equals(user.getId())) area.append(p[1] + "\n");
        }
        frame.show("Notifications", new JScrollPane(area), null);
    }

    void profile() {
        JTextField name = new JTextField(user.getName()), mail = new JTextField(user.email),
                dept = new JTextField(user.department), year = new JTextField(user.year);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        Object[] rows = {"ID", new JLabel(user.getId()), "Name", name, "Email", mail,
                "Department", dept, "Year", year};
        for (Object o : rows) form.add(o instanceof String s ? new JLabel(s) : (Component) o);
        JPanel holder = new JPanel();
        holder.add(form);
        JPanel actions = new JPanel();
        actions.add(Ui.button("Save", () -> {
            data.require(name.getText().trim());
            if (!mail.getText().isBlank()) data.checkEmail(mail.getText().trim());
            user.setName(name.getText().trim());
            user.email = mail.getText().trim();
            user.department = dept.getText().trim();
            user.year = year.getText().trim();
            data.save();
            JOptionPane.showMessageDialog(frame, "Profile saved.");
        }));
        frame.show("My Profile", holder, actions);
    }

    void changePassword() throws Exception {
        String next = JOptionPane.showInputDialog(frame, "New password:");
        if (next == null) return;
        data.require(next);
        user.setPassword(next);
        data.save();
    }
}
