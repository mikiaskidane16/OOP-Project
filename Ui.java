package view;

import java.awt.*;
import javax.swing.*;

/** Shared colours, buttons and error handling. */
class Ui {
    static final Color BLUE = new Color(30, 77, 140);
    interface Action { void run() throws Exception; }

    static JButton button(String text, Action action) {
        JButton b = new JButton(text);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setBackground(BLUE);
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        b.addActionListener(click -> {
            try {
                action.run();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(b, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return b;
    }
    /** A simple drawn placeholder used as logo and event image. */
    static ImageIcon picture(String text, int width, int height) {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width, height, 1);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.getHSBColor(Math.abs(text.hashCode() % 100) / 100f, 0.6f, 0.65f));
        g.fillRect(0, 0, width, height);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, height / 2));
        String letters = text.substring(0, Math.min(2, text.length())).toUpperCase();
        FontMetrics m = g.getFontMetrics();
        g.drawString(letters, (width - m.stringWidth(letters)) / 2, (height + m.getAscent()) / 2 - 2);
        g.dispose();
        return new ImageIcon(image);
    }
    static JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        label.setForeground(BLUE);
        label.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        return label;
    }
    static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
