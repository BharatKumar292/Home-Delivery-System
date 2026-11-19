import customer.CustomerDashboard;
import admin.AdminDashboard;
import database.DBConnection;
import rider.RiderDashboard;
import service.AppContext;
import ui.UI;

import javax.swing.*;
import java.awt.*;

/**
 * Starting point of the Home Delivery System.
 * Opens a small launcher; the Customer, Admin and Rider windows all share the
 * same in-memory queues, so open them from here (not as separate programs).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // the default look is fine too
        }

        try {
            DBConnection.testConnection();
            AppContext.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Could not start the system.\n\n" + e.getMessage()
                + "\n\n1. Start MySQL.\n2. Run database/schema.sql once.\n"
                + "3. Copy config.example.properties to config.properties\n"
                + "    and enter your MySQL user and password.",
                "Home Delivery System", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        showLauncher();
    }

    private static void showLauncher() {
        JFrame frame = new JFrame("Home Delivery System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(UI.banner("Home Delivery System", "Choose who you are"), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 10, 10));
        buttons.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        buttons.add(UI.primary("Customer  -  order food", CustomerDashboard::showWindow));
        buttons.add(UI.primary("Admin  -  dispatch and manage", () -> openAdmin(frame)));
        buttons.add(UI.primary("Rider  -  deliver orders", RiderDashboard::showWindow));
        frame.add(buttons, BorderLayout.CENTER);

        JLabel note = new JLabel("<html><center>Closing this window closes all windows.</center></html>",
                SwingConstants.CENTER);
        note.setForeground(Color.GRAY);
        note.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        frame.add(note, BorderLayout.SOUTH);

        frame.setSize(420, 340);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void openAdmin(JFrame parent) {
        String expected = DBConnection.setting("admin.password", "ADMIN_PASSWORD", "admin123");

        JPasswordField field = new JPasswordField(14);
        int answer = JOptionPane.showConfirmDialog(parent, field, "Admin password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        if (!new String(field.getPassword()).equals(expected)) {
            JOptionPane.showMessageDialog(parent, "Wrong password.", "Admin",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        AdminDashboard.showWindow();
    }
}
