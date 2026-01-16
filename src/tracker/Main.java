package tracker;

import javax.swing.*;

public class Main {
	public static void main(String [] args) {
		
		DatabaseManager db = new DatabaseManager();
		
		db.createTable();
		
		SwingUtilities.invokeLater(() -> {
			TrackerFrame frame = new TrackerFrame(db);
			frame.setVisible(true);
			
		});
	}

}
