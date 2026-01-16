package tracker;

import javax.swing.*;

public class TrackerFrame extends JFrame {

    public TrackerFrame(DatabaseManager db) {
        setTitle("Пук и Среньк");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        add(new TrackerPanel(db)); 
    }
}