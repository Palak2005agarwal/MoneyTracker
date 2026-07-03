package moneytracker;

import javax.swing.JOptionPane;
import moneytracker.db.DatabaseConnection;
import moneytracker.ui.LoginFrame;

public class MoneyTracker {
    public static void main(String[] args) {
        /* Set the System Look and Feel */
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Initialize Database inside a try-catch for exception handling
        try {
            DatabaseConnection.initializeDatabase();
            
            /* Create and display the Login JFrame */
            java.awt.EventQueue.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new LoginFrame().setVisible(true);
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Database Connection Error: " + e.getMessage() + "\n" +
                "Please make sure MySQL is running on port 3306 with root/root.", 
                "Database Initialization Failure", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
