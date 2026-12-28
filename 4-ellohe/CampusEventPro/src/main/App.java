package main;

import javax.swing.SwingUtilities;
import service.DataStore;
import view.LoginFrame;

public class App {
    public static void main(String[] args) throws Exception {
        DataStore data = new DataStore("campus.tsv");
        SwingUtilities.invokeLater(() -> new LoginFrame(data));
    }
}
