package ui;

import model.Order;
import model.OrderItem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Small helpers shared by the Customer, Admin and Rider windows. */
public final class UI {

    public static final Color BRAND = new Color(0xE8, 0x5D, 0x04);
    public static final Color DARK = new Color(0x2B, 0x2D, 0x42);
    public static final Color LIGHT = new Color(0xF7, 0xF3, 0xEE);

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd MMM HH:mm");
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    private UI() { }

    // ---------- text formatting ----------

    public static String money(BigDecimal amount) {
        return "Rs. " + MONEY.format(amount == null ? BigDecimal.ZERO : amount);
    }

    public static String time(LocalDateTime t) {
        return t == null ? "-" : t.format(TIME);
    }

    public static String status(String s) {
        if (s == null) return "-";
        String lower = s.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public static String priorityName(int p) {
        if (p >= Order.PRIORITY_EXPRESS) return "Express";
        if (p >= Order.PRIORITY_HIGH) return "High";
        return "Normal";
    }

    public static String orderDetails(Order o) {
        StringBuilder sb = new StringBuilder();
        sb.append("Order #").append(o.getOrderId()).append("\n");
        sb.append("Status:    ").append(status(o.getOrderStatus())).append("\n");
        sb.append("Placed:    ").append(time(o.getOrderDate())).append("\n");
        sb.append("Priority:  ").append(priorityName(o.getPriority()))
          .append(" (").append(o.getPriority()).append(")\n");
        sb.append("Area:      ").append(o.getDeliveryArea()).append("\n");
        sb.append("Address:   ").append(o.getDeliveryAddress()).append("\n");
        sb.append("Rider:     ").append(o.getRiderId() == null ? "not assigned yet"
                : "#" + o.getRiderId()).append("\n\nItems:\n");
        for (OrderItem item : o.getItems()) {
            sb.append("  ").append(item.getQuantity()).append(" x ").append(item.getFoodName())
              .append("   ").append(money(item.getSubtotal())).append("\n");
        }
        sb.append("\nSubtotal:  ").append(money(o.getSubtotal())).append("\n");
        sb.append("Delivery:  ").append(money(o.getDeliveryFee())).append("\n");
        sb.append("TOTAL:     ").append(money(o.getTotalAmount())).append("\n");
        return sb.toString();
    }

    // ---------- components ----------

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.setAutoCreateRowSorter(false);   // the order is part of the demonstration
        return t;
    }

    /** Centres the text of the given columns. */
    public static void center(JTable t, int... columns) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : columns) t.getColumnModel().getColumn(c).setCellRenderer(r);
    }

    public static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    public static JButton primary(String text, Runnable action) {
        JButton b = button(text, action);
        b.setBackground(BRAND);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        return b;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 18f));
        l.setForeground(DARK);
        return l;
    }

    public static JPanel titled(String title, JComponent inner) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    public static JPanel flow(Component... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component c : parts) p.add(c);
        return p;
    }

    public static JPanel banner(String text, String subtitle) {
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel(text);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel sub = new JLabel(subtitle);
        sub.setForeground(new Color(0xE0, 0xE0, 0xE0));
        p.add(title);
        p.add(sub);
        return p;
    }

    // ---------- windows ----------

    /** Opens a panel in its own window. */
    public static JFrame window(String title, JComponent content, int width, int height) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(content);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        return frame;
    }

    /** Changes the title of the window that contains the component. */
    public static void setWindowTitle(Component inside, String title) {
        Window w = SwingUtilities.getWindowAncestor(inside);
        if (w instanceof Frame) ((Frame) w).setTitle(title);
    }

    // ---------- dialogs ----------

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Home Delivery System",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void error(Component parent, Throwable t) {
        String message;
        if (t instanceof SQLException) {
            message = "Database problem:\n" + t.getMessage()
                    + "\n\nCheck that MySQL is running and that config.properties is correct.";
        } else if (t instanceof IllegalArgumentException || t instanceof IllegalStateException) {
            message = t.getMessage();
        } else {
            message = "Unexpected error: " + t;
        }
        JOptionPane.showMessageDialog(parent, message, "Home Delivery System",
                JOptionPane.WARNING_MESSAGE);
    }

    /** Runs an action that may throw and shows any problem in a dialog. */
    public static void run(Component parent, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Exception e) {
            error(parent, e);
        }
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}
