package view;

import java.awt.*;
import javax.swing.*;
import service.DataStore;

public class LoginFrame extends JFrame {
    public LoginFrame(DataStore data) {
        super("Campus Event Management - Login");
        JTextField id = new JTextField(16);
        JPasswordField password = new JPasswordField(16);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        form.add(new JLabel("ID / username")); form.add(id);
        form.add(new JLabel("Password")); form.add(password);

        JPanel buttons = new JPanel();
        buttons.add(Ui.button("Login", () -> {
            new MainFrame(data, data.login(id.getText().trim(), new String(password.getPassword())));
            dispose();
        }));
        buttons.add(Ui.button("Register", () -> {
            JTextField sid = new JTextField(), name = new JTextField(), mail = new JTextField(),
                    dept = new JTextField();
            JComboBox<String> year = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
            JPasswordField first = new JPasswordField(), again = new JPasswordField();
            Object[] fields = {"Full name", name, "Student ID", sid, "University email", mail,
                    "Department", dept, "Year of study", year, "Password", first, "Confirm password", again};
            if (JOptionPane.showConfirmDialog(this, fields, "Student Registration",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            String secret = new String(first.getPassword());
            if (!secret.equals(new String(again.getPassword())))
                throw new IllegalArgumentException("Passwords do not match.");
            data.addStudent(sid.getText().trim(), name.getText().trim(), mail.getText().trim(),
                    dept.getText().trim(), (String) year.getSelectedItem(), secret);
            JOptionPane.showMessageDialog(this, "Account created. You can now log in.");
        }));
        buttons.add(Ui.button("Forgot password", () ->
                JOptionPane.showMessageDialog(this, "Please ask the administrator. (Demo only)")));

        JLabel heading = Ui.title("Welcome to Campus Events");
        heading.setIcon(Ui.picture("CE", 56, 56));
        add(heading, BorderLayout.NORTH);
        add(form);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }
}
