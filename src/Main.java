import customer.CustomerDashboard;
import admin.AdminDashboard;
import database.DBConnection;
import rider.RiderDashboard;
import service.AppContext;
import ui.FoodImages;
import ui.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * Starting point of the Home Delivery System.
 * Opens a launcher; the Customer, Admin and Rider windows all share the
 * same in-memory queues, so open them from here (not as separate programs).
 */
public class Main {

    private static JFrame launcher;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    /** Builds the launcher (also used again when the theme is changed). */
    public static JPanel buildLauncherPanel() {
        JPanel root = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UI.banner("Home Delivery System", "Fast, fair and organised delivery"),
                BorderLayout.NORTH);
        top.add(foodStrip(), BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setBorder(new EmptyBorder(22, 22, 12, 22));
        cards.add(roleCard("Customer", "Browse the menu, build a cart, place and track orders.",
                UI.BRAND, "Open Customer", CustomerDashboard::showWindow));
        cards.add(roleCard("Admin", "Dispatch orders, manage menu, riders, roads and reports.",
                UI.DARK, "Open Admin", () -> openAdmin(root)));
        cards.add(roleCard("Rider", "See your deliveries, follow the route and update status.",
                UI.GOOD, "Open Rider", RiderDashboard::showWindow));
        root.add(cards, BorderLayout.CENTER);

        // setting: colour theme (applies to every window opened afterwards)
        JComboBox<String> themeBox = new JComboBox<>(UI.themeNames());
        themeBox.setPrototypeDisplayValue("Sunset Orange   ");
        themeBox.setSelectedItem(UI.currentTheme());
        themeBox.addActionListener(e -> {
            UI.setTheme((String) themeBox.getSelectedItem());
            // wait until the drop-down list has closed, then rebuild the launcher
            SwingUtilities.invokeLater(Main::rebuildLauncher);
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        footer.add(new JLabel("Colour theme:"));
        footer.add(themeBox);
        JLabel note = new JLabel("  Closing this window closes all windows.");
        note.setForeground(Color.GRAY);
        footer.add(note);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    // a row of food pictures under the banner
    private static JPanel foodStrip() {
        String[][] foods = { { "Zinger Burger", "Fast Food" }, { "Fajita Pizza", "Pizza" },
                { "Chicken Biryani", "Desi" }, { "French Fries", "Fast Food" },
                { "Mango Shake", "Drinks" }, { "Gulab Jamun", "Desserts" } };

        JPanel strip = new JPanel(new GridLayout(1, foods.length, 14, 0));
        strip.setBackground(Color.WHITE);
        strip.setBorder(new EmptyBorder(14, 22, 14, 22));
        for (String[] f : foods) {
            JLabel picture = new JLabel(FoodImages.get(f[0], f[1], 96), SwingConstants.CENTER);
            picture.setText("<html><center>" + f[0] + "</center></html>");
            picture.setVerticalTextPosition(SwingConstants.BOTTOM);
            picture.setHorizontalTextPosition(SwingConstants.CENTER);
            picture.setForeground(new Color(0x44, 0x44, 0x44));
            strip.add(picture);
        }
        return strip;
    }

    private static JPanel roleCard(String title, String text, Color colour,
                                   String buttonText, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(6, 0, 0, 0, colour), new EmptyBorder(16, 16, 16, 16)));

        JLabel name = new JLabel(title);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 20f));
        name.setForeground(colour);

        JLabel description = new JLabel("<html>" + text + "</html>");
        description.setForeground(new Color(0x55, 0x55, 0x55));
        description.setVerticalAlignment(SwingConstants.TOP);

        JButton open = UI.primary(buttonText, action);
        open.setBackground(colour);

        card.add(name, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(open, BorderLayout.SOUTH);
        return card;
    }

    private static void start() {
        UI.install();

        try {
            DBConnection.testConnection();
            AppContext.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Could not start the system.\n\n" + e.getMessage()
                + "\n\n1. Start MySQL.\n2. Run database/schema.sql once.\n"
                + "3. Copy src/config.example.properties to src/config.properties\n"
                + "    and enter your MySQL user and password.",
                "Home Delivery System", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        launcher = new JFrame("Home Delivery System");
        launcher.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        launcher.setLayout(new BorderLayout());
        launcher.add(buildLauncherPanel(), BorderLayout.CENTER);
        launcher.setSize(900, 560);
        launcher.setLocationRelativeTo(null);
        launcher.setVisible(true);
    }

    private static void rebuildLauncher() {
        Container content = launcher.getContentPane();
        content.removeAll();
        content.add(buildLauncherPanel(), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private static void openAdmin(Component parent) {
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
