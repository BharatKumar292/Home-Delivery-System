package ui;

import model.Order;
import model.OrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Small helpers shared by the Customer, Admin and Rider windows. */
public final class UI {

    // Theme colours. They can be changed with setTheme() before a window is opened.
    public static Color BRAND = new Color(0xE8, 0x5D, 0x04);
    public static Color DARK = new Color(0x2B, 0x2D, 0x42);
    public static final Color ZEBRA = new Color(0xF3, 0xF6, 0xFB);
    public static final Color GOOD = new Color(0x1E, 0x8E, 0x3E);
    public static final Color WARN = new Color(0xD9, 0x7A, 0x00);
    public static final Color BAD = new Color(0xC6, 0x28, 0x28);
    public static final Color INFO = new Color(0x1A, 0x6F, 0xC9);

    /** Theme name -> {brand colour, dark colour}. */
    private static final String[] THEME_NAMES =
            { "Sunset Orange", "Ocean Blue", "Forest Green", "Royal Purple", "Ruby Red" };
    private static final int[][] THEME_COLOURS = {
            { 0xE85D04, 0x2B2D42 }, { 0x1A73E8, 0x1B2A41 }, { 0x2E9E5B, 0x1F3B2D },
            { 0x7B4DD6, 0x2A2145 }, { 0xD62839, 0x3A1F2B } };
    private static String themeName = THEME_NAMES[0];

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd MMM HH:mm");
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    private UI() { }

    // ---------- theme ----------

    public static String[] themeNames() { return THEME_NAMES.clone(); }

    public static String currentTheme() { return themeName; }

    /** Changes the colours used by windows that are opened after this call. */
    public static void setTheme(String name) {
        for (int i = 0; i < THEME_NAMES.length; i++) {
            if (THEME_NAMES[i].equals(name)) {
                BRAND = new Color(THEME_COLOURS[i][0]);
                DARK = new Color(THEME_COLOURS[i][1]);
                themeName = name;
            }
        }
    }

    /** Look and feel + fonts. Call once at start-up, before any window is created. */
    public static void install() {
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

        UIManager.put("defaultFont", new FontUIResource("Segoe UI", Font.PLAIN, 13));
        UIManager.put("control", new Color(0xF4, 0xF6, 0xFA));
        UIManager.put("TabbedPane.contentAreaColor", new Color(0xF4, 0xF6, 0xFA));
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
    }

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
        JTable t = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (c instanceof JComponent) ((JComponent) c).setOpaque(true);

                if (isRowSelected(row)) {
                    c.setBackground(BRAND);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA);
                    c.setForeground(new Color(0x22, 0x22, 0x22));
                    colourSpecialCells(this, c, row, column);
                }
                return c;
            }
        };
        t.setRowHeight(30);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setBorder(BorderFactory.createEmptyBorder());
        t.setFont(t.getFont().deriveFont(13f));

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 32));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        table, value, false, false, row, column);
                l.setOpaque(true);
                l.setBackground(DARK);
                l.setForeground(Color.WHITE);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        });
        return t;
    }

    // Status words get a colour so the table can be read at a glance.
    private static void colourSpecialCells(JTable t, Component c, int row, int column) {
        String name = t.getColumnName(column);
        Object value = t.getValueAt(row, column);
        if (value == null) return;
        String text = value.toString().toLowerCase();

        Color colour = null;
        if (name.equals("Status")) {
            if (text.startsWith("delivered")) colour = GOOD;
            else if (text.startsWith("pending") || text.startsWith("confirmed")) colour = WARN;
            else if (text.startsWith("assigned") || text.startsWith("out for")) colour = INFO;
            else if (text.startsWith("cancel") || text.startsWith("reject")
                  || text.startsWith("delivery failed") || text.equals("blocked")) colour = BAD;
            else if (text.equals("open")) colour = GOOD;
        } else if (name.equals("Priority")) {
            if (text.equals("express")) colour = BAD;
            else if (text.equals("high")) colour = WARN;
        } else if (name.equals("Available") || name.equals("On duty")) {
            colour = text.equals("yes") ? GOOD : BAD;
        }

        if (colour != null) {
            c.setForeground(colour);
            c.setFont(c.getFont().deriveFont(Font.BOLD));
        }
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
        return coloured(text, action, BRAND);
    }

    /** Red button for risky actions (reject, cancel). */
    public static JButton danger(String text, Runnable action) {
        return coloured(text, action, BAD);
    }

    private static JButton coloured(String text, Runnable action, Color colour) {
        JButton b = button(text, action);
        b.setBackground(colour);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** A small card with a coloured edge, a title and a big number. */
    public static JPanel statCard(String title, JLabel value, Color colour) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 6, 0, 0, colour), new EmptyBorder(10, 14, 10, 14)));

        JLabel t = new JLabel(title.toUpperCase());
        t.setForeground(Color.GRAY);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 11f));

        value.setFont(value.getFont().deriveFont(Font.BOLD, 28f));
        value.setForeground(colour);

        card.add(t, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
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

    /** Dark header with a soft colour gradient. */
    public static JPanel banner(String text, String subtitle) {
        return banner(text, subtitle, null);
    }

    /** Same banner with a component (for example a button) at the right side. */
    public static JPanel banner(String text, String subtitle, JComponent east) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, DARK, getWidth(), 0, BRAND));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel texts = new JPanel(new GridLayout(0, 1));
        texts.setOpaque(false);
        JLabel title = new JLabel(text);
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel sub = new JLabel(subtitle);
        sub.setForeground(new Color(0xF0, 0xF0, 0xF0));
        texts.add(title);
        texts.add(sub);

        p.add(texts, BorderLayout.CENTER);
        if (east != null) p.add(east, BorderLayout.EAST);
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
