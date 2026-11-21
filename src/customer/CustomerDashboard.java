package customer;

import dsa.DeliveryGraph;
import model.Category;
import model.Customer;
import model.FoodItem;
import model.Order;
import model.OrderStatusHistory;
import service.AppContext;
import service.Cart;
import service.CityMap;
import service.DeliveryService;
import service.OrderService;
import ui.FoodImages;
import ui.UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer window: log in / register, browse the menu (Binary Search Tree),
 * build a cart (linked list + undo stack), place a normal / express order,
 * track an order (hash table) and cancel it.
 */
public class CustomerDashboard extends JPanel {

    /** Item for combo boxes: shows a label but remembers an id / value. */
    private static class Choice {
        final int id;
        final String label;
        Choice(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    private static final String LOGIN = "login";
    private static final String MAIN = "main";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private Customer customer;
    private final Cart cart = new Cart();

    // login / register
    private final JTextField loginPhone = new JTextField(16);
    private final JTextField regName = new JTextField(20);
    private final JTextField regPhone = new JTextField(20);
    private final JTextField regEmail = new JTextField(20);
    private final JTextField regAddress = new JTextField(20);

    // menu + cart
    private final JTextField searchField = new JTextField(14);
    private final JComboBox<Choice> categoryBox = new JComboBox<>();
    private final DefaultTableModel menuModel =
            UI.model("Photo", "Food", "Category", "Price", "Stock", "Description");
    private final JTable menuTable = UI.table(menuModel);
    private List<FoodItem> shownItems = new ArrayList<>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

    private final DefaultTableModel cartModel = UI.model("Item", "Qty", "Price", "Total");
    private final JTable cartTable = UI.table(cartModel);
    private final JComboBox<String> areaBox = new JComboBox<>();
    private final JTextField addressField = new JTextField(22);
    private final JComboBox<Choice> priorityBox = new JComboBox<>();
    private final JLabel totalsLabel = new JLabel(" ");
    private final JLabel menuInfoLabel = new JLabel(" ");

    // orders
    private final JTextField trackField = new JTextField(8);
    private final JTextArea detailsArea = new JTextArea(14, 36);
    private final DefaultTableModel ordersModel =
            UI.model("Order", "Placed", "Status", "Priority", "Total");
    private final JTable ordersTable = UI.table(ordersModel);
    private List<Order> myOrders = new ArrayList<>();

    /** Opens the customer window. */
    public static void showWindow() {
        UI.window("Home Delivery System - Customer", new CustomerDashboard(), 1100, 700);
    }

    public CustomerDashboard() {
        super(new BorderLayout());

        root.add(buildLoginCard(), LOGIN);
        root.add(new JPanel(), MAIN);
        add(root, BorderLayout.CENTER);
        cards.show(root, LOGIN);
    }

    // =====================================================================
    //  LOGIN / REGISTER
    // =====================================================================

    private JComponent buildLoginCard() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.add(UI.banner("Customer", "Log in with your phone number or create an account"),
                  BorderLayout.NORTH);

        JPanel login = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        login.add(new JLabel("Phone number:"));
        login.add(loginPhone);
        login.add(UI.primary("Log in", this::doLogin));
        loginPhone.addActionListener(e -> doLogin());

        JPanel register = new JPanel(new GridLayout(0, 2, 8, 8));
        register.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        register.add(new JLabel("Name:"));            register.add(regName);
        register.add(new JLabel("Phone:"));           register.add(regPhone);
        register.add(new JLabel("Email (optional):")); register.add(regEmail);
        register.add(new JLabel("Address:"));         register.add(regAddress);
        register.add(new JLabel());
        register.add(UI.primary("Create account", this::doRegister));

        JPanel registerWrap = new JPanel(new BorderLayout());
        registerWrap.add(register, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Log in", login);
        tabs.addTab("New customer", registerWrap);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        centre.add(tabs, BorderLayout.NORTH);
        JLabel hint = new JLabel("Demo account: phone 03001234567");
        hint.setForeground(Color.GRAY);
        centre.add(hint, BorderLayout.SOUTH);

        outer.add(centre, BorderLayout.CENTER);
        return outer;
    }

    private void doLogin() {
        UI.run(this, () -> {
            Customer found = AppContext.customers.findCustomerByPhone(loginPhone.getText());
            if (found == null) {
                UI.info(this, "No customer with this phone number. Use the 'New customer' tab.");
                return;
            }
            startSession(found);
        });
    }

    private void doRegister() {
        UI.run(this, () -> {
            Customer c = new Customer(0, regName.getText(), regPhone.getText(),
                    regEmail.getText(), regAddress.getText(), null);
            int id = AppContext.customers.registerCustomer(c);
            startSession(AppContext.customers.getCustomerById(id));
        });
    }

    private void startSession(Customer c) throws Exception {
        customer = c;
        cart.clear();
        AppContext.menu.reload();

        root.add(buildMainCard(), MAIN);
        cards.show(root, MAIN);
        UI.setWindowTitle(this, "Home Delivery System - " + c.getName());

        refreshMenu();
        refreshCart();
        refreshOrders();
    }

    // =====================================================================
    //  MAIN SCREEN
    // =====================================================================

    private JComponent buildMainCard() {
        JPanel outer = new JPanel(new BorderLayout());

        JButton logout = UI.button("Log out", () -> {
            customer = null;
            cart.clear();
            loginPhone.setText("");
            UI.setWindowTitle(this, "Home Delivery System - Customer");
            cards.show(root, LOGIN);
        });
        JPanel top = UI.banner("Welcome, " + customer.getName(),
                "Phone " + customer.getPhone() + "   |   " + customer.getAddress(), logout);
        outer.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Menu & Cart", buildMenuTab());
        tabs.addTab("My Orders & Tracking", buildOrdersTab());
        outer.add(tabs, BorderLayout.CENTER);
        return outer;
    }

    // ---------------------------------------------------------------- menu tab

    private JComponent buildMenuTab() {
        // --- left: menu ---
        categoryBox.removeAllItems();
        categoryBox.addItem(new Choice(0, "All categories"));
        for (Category c : AppContext.menu.getCategories()) {
            categoryBox.addItem(new Choice(c.getCategoryId(), c.getCategoryName()));
        }
        categoryBox.addActionListener(e -> refreshMenu());
        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::refreshMenu));

        JPanel filters = UI.flow(new JLabel("Search (name starts with):"), searchField,
                new JLabel("Category:"), categoryBox);

        JPanel addRow = UI.flow(new JLabel("Quantity:"), quantitySpinner,
                UI.primary("Add to cart", this::addSelectedToCart), menuInfoLabel);

        JPanel left = new JPanel(new BorderLayout());
        left.add(filters, BorderLayout.NORTH);
        left.add(new JScrollPane(menuTable), BorderLayout.CENTER);
        left.add(addRow, BorderLayout.SOUTH);
        menuTable.setRowHeight(68);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(76);
        menuTable.getColumnModel().getColumn(0).setMaxWidth(84);
        menuTable.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, null, sel, focus, row, col);
                l.setIcon(v instanceof Icon ? (Icon) v : null);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                return l;
            }
        });
        menuTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(95);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(105);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(55);
        menuTable.getColumnModel().getColumn(5).setPreferredWidth(220);
        UI.center(menuTable, 3, 4);

        // --- right: cart ---
        priorityBox.removeAllItems();
        priorityBox.addItem(new Choice(Order.PRIORITY_NORMAL,
                "Normal - " + UI.money(OrderService.feeFor(Order.PRIORITY_NORMAL))));
        priorityBox.addItem(new Choice(Order.PRIORITY_HIGH,
                "High - " + UI.money(OrderService.feeFor(Order.PRIORITY_HIGH))));
        priorityBox.addItem(new Choice(Order.PRIORITY_EXPRESS,
                "Express - " + UI.money(OrderService.feeFor(Order.PRIORITY_EXPRESS))));
        priorityBox.addActionListener(e -> refreshCart());

        areaBox.removeAllItems();
        for (String place : AppContext.map.getLocations()) {
            if (!place.equals(CityMap.HUB)) areaBox.addItem(place);
        }
        addressField.setText(customer.getAddress());

        JPanel cartButtons = UI.flow(
                UI.button("Remove", this::removeSelectedFromCart),
                UI.button("Undo", this::undoCart),
                UI.button("Clear", () -> { cart.clear(); refreshCart(); }));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Delivery area:"));  form.add(areaBox);
        form.add(new JLabel("Address / house:")); form.add(addressField);
        form.add(new JLabel("Speed:"));          form.add(priorityBox);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(form, BorderLayout.NORTH);
        bottom.add(totalsLabel, BorderLayout.CENTER);
        bottom.add(UI.primary("Place order", this::placeOrder), BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.add(cartButtons, BorderLayout.NORTH);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);
        right.setPreferredSize(new Dimension(420, 100));
        UI.center(cartTable, 1);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                UI.titled("Menu (sorted by name)", left), UI.titled("Your cart", right));
        split.setResizeWeight(0.6);
        split.setDividerLocation(650);
        return split;
    }

    private void refreshMenu() {
        if (customer == null) return;
        UI.run(this, () -> {
            Choice category = (Choice) categoryBox.getSelectedItem();
            List<FoodItem> found = AppContext.menu.searchByPrefix(searchField.getText(), true);

            shownItems = new ArrayList<>();
            menuModel.setRowCount(0);
            for (FoodItem f : found) {
                if (category != null && category.id != 0 && f.getCategoryId() != category.id) continue;
                shownItems.add(f);
                String categoryName = AppContext.menu.categoryName(f.getCategoryId());
                menuModel.addRow(new Object[] { FoodImages.get(f.getFoodName(), categoryName, 60),
                        f.getFoodName(), categoryName,
                        UI.money(f.getPrice()), f.getStockQuantity(), f.getDescription() });
            }
            menuInfoLabel.setText(shownItems.size() + " item(s)");
        });
    }

    private FoodItem selectedFood() {
        int row = menuTable.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) {
            throw new IllegalArgumentException("Select a food item from the menu first.");
        }
        return shownItems.get(row);
    }

    private void addSelectedToCart() {
        UI.run(this, () -> {
            cart.add(selectedFood(), (Integer) quantitySpinner.getValue());
            quantitySpinner.setValue(1);
            refreshCart();
        });
    }

    private void removeSelectedFromCart() {
        UI.run(this, () -> {
            int row = cartTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a cart line first.");
            Cart.Line line = cart.getLines().get(row);
            FoodItem food = AppContext.menu.searchByPrefix(line.getName(), false).stream()
                    .filter(f -> f.getFoodId() == line.getFoodId()).findFirst().orElse(null);
            if (food == null) throw new IllegalStateException("Item is no longer on the menu.");
            cart.remove(food);
            refreshCart();
        });
    }

    private void undoCart() {
        if (!cart.undo()) UI.info(this, "There is nothing to undo.");
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (Cart.Line l : cart.getLines()) {
            cartModel.addRow(new Object[] { l.getName(), l.getQuantity(),
                    UI.money(l.getUnitPrice()), UI.money(l.getLineTotal()) });
        }

        Choice speed = (Choice) priorityBox.getSelectedItem();
        BigDecimal fee = speed == null ? BigDecimal.ZERO : OrderService.feeFor(speed.id);
        BigDecimal subtotal = cart.getSubtotal();
        totalsLabel.setText("<html>Subtotal: " + UI.money(subtotal)
                + "<br>Delivery: " + UI.money(cart.isEmpty() ? BigDecimal.ZERO : fee)
                + "<br><b><font size=+1>Total: "
                + UI.money(cart.isEmpty() ? BigDecimal.ZERO : subtotal.add(fee))
                + "</font></b></html>");
    }

    private void placeOrder() {
        UI.run(this, () -> {
            if (cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");

            Choice speed = (Choice) priorityBox.getSelectedItem();
            String area = (String) areaBox.getSelectedItem();

            int id = AppContext.delivery.placeOrder(customer.getCustomerId(),
                    addressField.getText(), area, cart.toMap(), speed.id);

            cart.clear();
            refreshCart();
            refreshMenu();
            refreshOrders();
            trackField.setText(String.valueOf(id));
            UI.info(this, "Order #" + id + " has been placed.\nYou can follow it in 'My Orders & Tracking'.");
        });
    }

    // --------------------------------------------------------------- orders tab

    private JComponent buildOrdersTab() {
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel track = UI.flow(new JLabel("Order number:"), trackField,
                UI.primary("Track", this::trackOrder),
                UI.button("Refresh my orders", this::refreshOrders),
                UI.danger("Cancel selected order", this::cancelSelectedOrder));
        trackField.addActionListener(e -> trackOrder());

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = ordersTable.getSelectedRow();
            if (row >= 0 && row < myOrders.size()) {
                trackField.setText(String.valueOf(myOrders.get(row).getOrderId()));
                showOrder(myOrders.get(row));
            }
        });
        UI.center(ordersTable, 0, 2, 3);

        JPanel left = new JPanel(new BorderLayout());
        left.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                UI.titled("My orders", left),
                UI.titled("Details & tracking", new JScrollPane(detailsArea)));
        split.setResizeWeight(0.5);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(track, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshOrders() {
        if (customer == null) return;
        UI.run(this, () -> {
            myOrders = AppContext.orders.getCustomerOrderHistory(customer.getCustomerId());
            ordersModel.setRowCount(0);
            for (Order o : myOrders) {
                ordersModel.addRow(new Object[] { o.getOrderId(), UI.time(o.getOrderDate()),
                        UI.status(o.getOrderStatus()), UI.priorityName(o.getPriority()),
                        UI.money(o.getTotalAmount()) });
            }
        });
    }

    private void trackOrder() {
        UI.run(this, () -> {
            int id;
            try {
                id = Integer.parseInt(trackField.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter the order number (digits only).");
            }

            // instant lookup in the hash table
            Order order = AppContext.delivery.trackOrder(id);
            if (order == null || order.getCustomerId() != customer.getCustomerId()) {
                detailsArea.setText("No order #" + id + " found in your account.");
                return;
            }
            showOrder(order);
        });
    }

    private void showOrder(Order order) {
        UI.run(this, () -> {
            StringBuilder sb = new StringBuilder(UI.orderDetails(order));

            if (!order.isFinished() && AppContext.map.hasLocation(order.getDeliveryArea())) {
                DeliveryGraph.Route route = AppContext.delivery.routeTo(order.getDeliveryArea());
                if (route.isReachable()) {
                    sb.append("\nRoute (shortest path):\n  ").append(route).append("\n");
                    sb.append(String.format("  %.1f km, about %d minutes\n", route.getDistanceKm(),
                            DeliveryService.estimateMinutes(route.getDistanceKm())));
                }
            }

            sb.append("\nStatus history:\n");
            for (OrderStatusHistory h : AppContext.history.getOrderHistory(order.getOrderId())) {
                sb.append("  ").append(UI.time(h.getChangedAt())).append("  ")
                  .append(h.getOldStatus() == null ? "-" : UI.status(h.getOldStatus()))
                  .append(" -> ").append(UI.status(h.getNewStatus()))
                  .append("  (").append(h.getChangedByRole().toLowerCase()).append(")\n");
            }
            detailsArea.setText(sb.toString());
            detailsArea.setCaretPosition(0);
        });
    }

    private void cancelSelectedOrder() {
        UI.run(this, () -> {
            int row = ordersTable.getSelectedRow();
            if (row < 0 || row >= myOrders.size()) {
                throw new IllegalArgumentException("Select one of your orders first.");
            }
            Order order = myOrders.get(row);
            if (!UI.confirm(this, "Cancel order #" + order.getOrderId() + "?")) return;

            AppContext.delivery.cancelByCustomer(order.getOrderId(), customer.getCustomerId());
            refreshOrders();
            refreshMenu();
            trackField.setText(String.valueOf(order.getOrderId()));
            trackOrder();
        });
    }

    // =====================================================================

    /** Calls a Runnable whenever a text field changes. */
    private static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable action;
        SimpleDocListener(Runnable action) { this.action = action; }
        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
    }
}
