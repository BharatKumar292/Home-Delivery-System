package admin;

import dsa.DeliveryGraph;
import model.Category;
import model.FoodItem;
import model.Order;
import model.OrderStatusHistory;
import model.Rider;
import service.AppContext;
import service.CityMap;
import service.DeliveryService;
import service.OrderDispatcher;
import service.ReportService;
import ui.UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin window: live queues and dispatch, menu management, riders,
 * roads and routes, sorted reports and order history.
 */
public class AdminDashboard extends JPanel {

    private static class Choice {
        final int id;
        final String label;
        Choice(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    // ---- dispatch tab
<<<<<<< HEAD
    private final JLabel priorityCount = new JLabel("0");
    private final JLabel normalCount = new JLabel("0");
    private final JLabel freeRiderCount = new JLabel("0");
    private final JLabel liveCount = new JLabel("0");
=======
    private final JLabel statsLabel = new JLabel(" ");
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6
    private final DefaultTableModel priorityModel =
            UI.model("Order", "Priority", "Area", "Waiting (min)", "Score");
    private final DefaultTableModel normalModel =
            UI.model("Order", "Priority", "Area", "Waiting (min)", "Score");
    private final DefaultTableModel liveModel =
            UI.model("Order", "Placed", "Status", "Priority", "Area", "Rider", "Total");
    private final JTable priorityTable = UI.table(priorityModel);
    private final JTable normalTable = UI.table(normalModel);
    private final JTable liveTable = UI.table(liveModel);
    private List<Order> liveOrders = new ArrayList<>();

    // ---- menu tab
    private final DefaultTableModel foodModel =
            UI.model("ID", "Food", "Category", "Price", "Stock", "Available");
    private final JTable foodTable = UI.table(foodModel);
    private List<FoodItem> foods = new ArrayList<>();
    private final JTextField foodName = new JTextField(14);
    private final JComboBox<Choice> foodCategory = new JComboBox<>();
    private final JTextField foodDescription = new JTextField(16);
    private final JTextField foodPrice = new JTextField(7);
    private final JTextField foodStock = new JTextField(5);
    private final JCheckBox foodAvailable = new JCheckBox("Available", true);
    private final JLabel treeLabel = new JLabel(" ");

    // ---- riders tab
    private final DefaultTableModel riderModel =
            UI.model("ID", "Name", "Phone", "Vehicle", "On duty", "Active deliveries");
    private final JTable riderTable = UI.table(riderModel);
    private List<Rider> riders = new ArrayList<>();
    private final DefaultTableModel ringModel = UI.model("Turn", "Next riders in the ring");
    private final JTextField riderName = new JTextField(12);
    private final JTextField riderPhone = new JTextField(11);
    private final JTextField riderVehicle = new JTextField(9);

    // ---- roads tab
    private final DefaultTableModel roadModel = UI.model("From", "To", "Distance (km)", "Status");
    private final JTable roadTable = UI.table(roadModel);
    private final JComboBox<String> routeArea = new JComboBox<>();
    private final JTextArea routeText = new JTextArea(6, 40);

    // ---- reports tab
    private final JComboBox<String> reportBox = new JComboBox<>(new String[] {
        "Sales: delivered orders by amount (merge sort)",
        "All orders by date (merge sort)",
        "Popular items (quick sort)",
        "Rider performance (quick sort)" });
    private final DefaultTableModel reportModel = UI.model(" ");
    private final JTable reportTable = UI.table(reportModel);
<<<<<<< HEAD
    private final JLabel reportInfo = new JLabel("0.00");
=======
    private final JLabel reportInfo = new JLabel(" ");
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6

    // ---- history tab
    private final JTextField historyOrderId = new JTextField(8);
    private final DefaultTableModel historyModel =
            UI.model("Time", "From", "To", "Changed by");

    /** Opens the admin window and loads its data. */
    public static void showWindow() {
        AdminDashboard d = new AdminDashboard();
        UI.window("Home Delivery System - Admin", d, 1200, 740);
        d.load();
    }

    public AdminDashboard() {
        super(new BorderLayout());

        add(UI.banner("Admin", "Dispatch orders, manage menu, riders and roads, see reports"),
            BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Orders & Dispatch", buildDispatchTab());
        tabs.addTab("Menu", buildMenuTab());
        tabs.addTab("Riders", buildRidersTab());
        tabs.addTab("Roads & Routes", buildRoadsTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addTab("Order History", buildHistoryTab());
        add(tabs, BorderLayout.CENTER);

        // aging changes the order of the queues with time, so refresh now and then
        new Timer(20_000, e -> { if (isShowing()) refreshDispatch(); }).start();
    }

    /** Loads the first data. Called after the window is created. */
    public void load() {
        refreshDispatch();
        refreshMenu();
        refreshRiders();
        refreshRoads();
    }

    // =====================================================================
    //  DISPATCH
    // =====================================================================

    private JComponent buildDispatchTab() {
        JPanel buttons = UI.flow(
                UI.primary("Dispatch next order", this::dispatchNext),
<<<<<<< HEAD
                UI.danger("Reject selected order", this::rejectSelected),
                UI.button("Refresh", this::refreshDispatch));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        cards.add(UI.statCard("Express / aged waiting", priorityCount, UI.BAD));
        cards.add(UI.statCard("Normal waiting", normalCount, UI.WARN));
        cards.add(UI.statCard("Free riders", freeRiderCount, UI.GOOD));
        cards.add(UI.statCard("Orders in progress", liveCount, UI.INFO));

        JPanel head = new JPanel(new BorderLayout());
        head.add(cards, BorderLayout.NORTH);
        head.add(buttons, BorderLayout.SOUTH);
=======
                UI.button("Reject selected order", this::rejectSelected),
                UI.button("Refresh", this::refreshDispatch), statsLabel);
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6

        UI.center(priorityTable, 0, 1, 3, 4);
        UI.center(normalTable, 0, 1, 3, 4);
        UI.center(liveTable, 0, 2, 3, 5);

        JPanel queues = new JPanel(new GridLayout(1, 2, 8, 0));
        queues.add(UI.titled("Priority queue (max-heap): express + aged orders - served first",
                             new JScrollPane(priorityTable)));
        queues.add(UI.titled("Normal queue (FIFO): served after the priority queue",
                             new JScrollPane(normalTable)));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, queues,
                UI.titled("All orders in progress", new JScrollPane(liveTable)));
        split.setResizeWeight(0.45);

        JPanel panel = new JPanel(new BorderLayout());
<<<<<<< HEAD
        panel.add(head, BorderLayout.NORTH);
=======
        panel.add(buttons, BorderLayout.NORTH);
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDispatch() {
        UI.run(this, () -> {
            LocalDateTime now = LocalDateTime.now();

<<<<<<< HEAD
            List<Order> heapView = AppContext.delivery.getPriorityQueueView();
            List<Order> fifoView = AppContext.delivery.getNormalQueueView();
            fillQueue(priorityModel, heapView, now);
            fillQueue(normalModel, fifoView, now);
=======
            fillQueue(priorityModel, AppContext.delivery.getPriorityQueueView(), now);
            fillQueue(normalModel, AppContext.delivery.getNormalQueueView(), now);
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6

            liveOrders = AppContext.delivery.getLiveOrders();
            liveModel.setRowCount(0);
            for (Order o : liveOrders) {
                liveModel.addRow(new Object[] { o.getOrderId(), UI.time(o.getOrderDate()),
                        UI.status(o.getOrderStatus()), UI.priorityName(o.getPriority()),
                        o.getDeliveryArea(), o.getRiderId() == null ? "-" : "#" + o.getRiderId(),
                        UI.money(o.getTotalAmount()) });
            }

<<<<<<< HEAD
            priorityCount.setText(String.valueOf(heapView.size()));
            normalCount.setText(String.valueOf(fifoView.size()));
            freeRiderCount.setText(String.valueOf(AppContext.riders.freeRiderCount()));
            liveCount.setText(String.valueOf(liveOrders.size()));
=======
            statsLabel.setText("  Waiting: " + AppContext.delivery.getWaitingCount()
                    + "   |   Free riders: " + AppContext.riders.freeRiderCount());
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6
            refreshRing();
        });
    }

    private void fillQueue(DefaultTableModel model, List<Order> orders, LocalDateTime now) {
        model.setRowCount(0);
        for (Order o : orders) {
            model.addRow(new Object[] { o.getOrderId(), UI.priorityName(o.getPriority()),
                    o.getDeliveryArea(),
                    String.format("%.1f", OrderDispatcher.minutesWaiting(o, now)),
                    String.format("%.1f", OrderDispatcher.score(o, now)) });
        }
    }

    private void dispatchNext() {
        UI.run(this, () -> {
            DeliveryService.DispatchResult r = AppContext.delivery.dispatchNext();
            DeliveryGraph.Route route = r.getRoute();
            refreshDispatch();
            refreshRiders();

            UI.info(this, "Order #" + r.getOrder().getOrderId() + " ("
                    + UI.priorityName(r.getOrder().getPriority()) + ") dispatched.\n\n"
                    + "Rider: " + r.getRider().getRiderName() + " (" + r.getRider().getPhone() + ")\n"
                    + "Route: " + route + "\n"
                    + String.format("Distance: %.1f km, about %d minutes",
                        route.getDistanceKm(), DeliveryService.estimateMinutes(route.getDistanceKm())));
        });
    }

    private void rejectSelected() {
        UI.run(this, () -> {
            int row = liveTable.getSelectedRow();
            if (row < 0 || row >= liveOrders.size()) {
                throw new IllegalArgumentException("Select an order in the table first.");
            }
            Order o = liveOrders.get(row);
            if (!UI.confirm(this, "Reject order #" + o.getOrderId() + "?\nThe stock will be returned.")) return;
            AppContext.delivery.rejectOrder(o.getOrderId());
            refreshDispatch();
            refreshMenu();
        });
    }

    // =====================================================================
    //  MENU
    // =====================================================================

    private JComponent buildMenuTab() {
        foodTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = foodTable.getSelectedRow();
            if (row < 0 || row >= foods.size()) return;
            FoodItem f = foods.get(row);
            foodName.setText(f.getFoodName());
            foodDescription.setText(f.getDescription() == null ? "" : f.getDescription());
            foodPrice.setText(f.getPrice().toPlainString());
            foodStock.setText(String.valueOf(f.getStockQuantity()));
            foodAvailable.setSelected(f.isAvailability());
            for (int i = 0; i < foodCategory.getItemCount(); i++) {
                if (foodCategory.getItemAt(i).id == f.getCategoryId()) foodCategory.setSelectedIndex(i);
            }
        });
        UI.center(foodTable, 0, 3, 4, 5);

        JPanel form = UI.flow(new JLabel("Name"), foodName, new JLabel("Category"), foodCategory,
                new JLabel("Description"), foodDescription, new JLabel("Price"), foodPrice,
                new JLabel("Stock"), foodStock, foodAvailable);

        JPanel buttons = UI.flow(
                UI.primary("Add new item", this::addFood),
                UI.button("Update selected", this::updateFood),
                UI.button("Add category...", this::addCategory),
                treeLabel);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(UI.titled("Menu (read from the Binary Search Tree, sorted by name)",
                  new JScrollPane(foodTable)), BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshMenu() {
        UI.run(this, () -> {
            AppContext.menu.reload();

            foodCategory.removeAllItems();
            for (Category c : AppContext.menu.getCategories()) {
                foodCategory.addItem(new Choice(c.getCategoryId(), c.getCategoryName()));
            }

            foods = AppContext.menu.getSortedMenu(false);
            foodModel.setRowCount(0);
            for (FoodItem f : foods) {
                foodModel.addRow(new Object[] { f.getFoodId(), f.getFoodName(),
                        AppContext.menu.categoryName(f.getCategoryId()), UI.money(f.getPrice()),
                        f.getStockQuantity(), f.isAvailability() ? "Yes" : "No" });
            }
            treeLabel.setText("   " + AppContext.menu.menuSize() + " items, tree height "
                    + AppContext.menu.treeHeight());
        });
    }

    private FoodItem readFoodForm(int id) {
        Choice category = (Choice) foodCategory.getSelectedItem();
        if (category == null) throw new IllegalArgumentException("Choose a category.");

        BigDecimal price;
        int stock;
        try {
            price = new BigDecimal(foodPrice.getText().trim());
            stock = Integer.parseInt(foodStock.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price and stock must be numbers.");
        }
        return new FoodItem(id, foodName.getText().trim(), category.id,
                foodDescription.getText().trim(), price, stock, foodAvailable.isSelected());
    }

    private void addFood() {
        UI.run(this, () -> {
            AppContext.menu.addFood(readFoodForm(0));
            refreshMenu();
        });
    }

    private void updateFood() {
        UI.run(this, () -> {
            int row = foodTable.getSelectedRow();
            if (row < 0 || row >= foods.size()) {
                throw new IllegalArgumentException("Select a food item in the table first.");
            }
            AppContext.menu.updateFood(readFoodForm(foods.get(row).getFoodId()));
            refreshMenu();
        });
    }

    private void addCategory() {
        String name = JOptionPane.showInputDialog(this, "New category name:");
        if (name == null) return;
        UI.run(this, () -> {
            AppContext.menu.addCategory(name);
            refreshMenu();
        });
    }

    // =====================================================================
    //  RIDERS
    // =====================================================================

    private JComponent buildRidersTab() {
        UI.center(riderTable, 0, 4, 5);

        JPanel add = UI.flow(new JLabel("Name"), riderName, new JLabel("Phone"), riderPhone,
                new JLabel("Vehicle"), riderVehicle,
                UI.primary("Add rider", this::addRider),
                UI.button("Toggle on / off duty", this::toggleDuty),
                UI.button("Refresh", () -> { refreshRiders(); refreshDispatch(); }));

        JPanel right = UI.titled("Rider ring (circular queue)", new JScrollPane(UI.table(ringModel)));
        right.setPreferredSize(new Dimension(260, 100));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(add, BorderLayout.NORTH);
        panel.add(UI.titled("All riders", new JScrollPane(riderTable)), BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private void refreshRiders() {
        UI.run(this, () -> {
            riders = AppContext.riders.getAllRiders();
            riderModel.setRowCount(0);
            for (Rider r : riders) {
                riderModel.addRow(new Object[] { r.getRiderId(), r.getRiderName(), r.getPhone(),
                        r.getVehicleType(), r.isAvailability() || r.getActiveDeliveries() > 0 ? "Yes" : "No",
                        r.getActiveDeliveries() });
            }
            refreshRing();
        });
    }

    private void refreshRing() {
        try {
            ringModel.setRowCount(0);
            int turn = 1;
            for (Rider r : AppContext.riders.getRingSnapshot()) {
                ringModel.addRow(new Object[] { turn++, r.getRiderName() });
            }
        } catch (Exception e) {
            UI.error(this, e);
        }
    }

    private void addRider() {
        UI.run(this, () -> {
            AppContext.riders.addRider(riderName.getText(), riderPhone.getText(), riderVehicle.getText());
            riderName.setText("");
            riderPhone.setText("");
            riderVehicle.setText("");
            refreshRiders();
            refreshDispatch();
        });
    }

    private void toggleDuty() {
        UI.run(this, () -> {
            int row = riderTable.getSelectedRow();
            if (row < 0 || row >= riders.size()) {
                throw new IllegalArgumentException("Select a rider first.");
            }
            Rider r = riders.get(row);
            AppContext.riders.setOnDuty(r.getRiderId(), !r.isAvailability());
            refreshRiders();
            refreshDispatch();
        });
    }

    // =====================================================================
    //  ROADS AND ROUTES
    // =====================================================================

    private JComponent buildRoadsTab() {
        UI.center(roadTable, 2, 3);

        JPanel buttons = UI.flow(
                UI.primary("Block / unblock selected road", this::toggleRoad),
                new JLabel("A blocked road is ignored by Dijkstra, so routes go around it."));

        routeArea.removeAllItems();
        for (String place : AppContext.map.getLocations()) {
            if (!place.equals(CityMap.HUB)) routeArea.addItem(place);
        }
        routeText.setEditable(false);
        routeText.setLineWrap(true);
        routeText.setWrapStyleWord(true);

        JPanel tester = new JPanel(new BorderLayout());
        tester.add(UI.flow(new JLabel("Route from the hub to:"), routeArea,
                UI.button("Find shortest route", this::testRoute)), BorderLayout.NORTH);
        tester.add(new JScrollPane(routeText), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(buttons, BorderLayout.NORTH);
        panel.add(UI.titled("Roads (sample map of Sukkur, distances are approximate)",
                  new JScrollPane(roadTable)), BorderLayout.CENTER);
        panel.add(UI.titled("Route tester (Dijkstra)", tester), BorderLayout.SOUTH);
        return panel;
    }

    private void refreshRoads() {
        int selected = roadTable.getSelectedRow();
        roadModel.setRowCount(0);
        for (String[] road : AppContext.map.getRoadList()) {
            roadModel.addRow(new Object[] { road[0], road[1],
                    AppContext.map.getRoadKm(road[0], road[1]),
                    AppContext.map.isRoadBlocked(road[0], road[1]) ? "BLOCKED" : "Open" });
        }
        if (selected >= 0 && selected < roadModel.getRowCount()) {
            roadTable.setRowSelectionInterval(selected, selected);
        }
    }

    private void toggleRoad() {
        UI.run(this, () -> {
            int row = roadTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a road first.");
            String from = (String) roadModel.getValueAt(row, 0);
            String to = (String) roadModel.getValueAt(row, 1);
            AppContext.map.setRoadBlocked(from, to, !AppContext.map.isRoadBlocked(from, to));
            refreshRoads();
            testRoute();
        });
    }

    private void testRoute() {
        String area = (String) routeArea.getSelectedItem();
        if (area == null) return;
        DeliveryGraph.Route route = AppContext.delivery.routeTo(area);
        if (route.isReachable()) {
            routeText.setText(route + String.format("%n%n%.1f km, about %d minutes",
                    route.getDistanceKm(), DeliveryService.estimateMinutes(route.getDistanceKm())));
        } else {
            routeText.setText("No open road leads to " + area + " right now.");
        }
    }

    // =====================================================================
    //  REPORTS
    // =====================================================================

    private JComponent buildReportsTab() {
        JPanel top = UI.flow(new JLabel("Report:"), reportBox,
<<<<<<< HEAD
                UI.primary("Show", this::showReport));
        JPanel revenue = UI.statCard("Total revenue (delivered orders)", reportInfo, UI.GOOD);
        revenue.setPreferredSize(new Dimension(320, 80));
        top.add(revenue);
=======
                UI.primary("Show", this::showReport), reportInfo);
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        return panel;
    }

    private void showReport() {
        UI.run(this, () -> {
            ReportService reports = AppContext.reports;
            int choice = reportBox.getSelectedIndex();
<<<<<<< HEAD
            reportInfo.setText(UI.money(reports.totalRevenue()));
=======
            reportInfo.setText("   Total revenue (delivered): " + UI.money(reports.totalRevenue()));
>>>>>>> 7c386f9bf29341d4dd84e4fccddb392310356fb6

            if (choice == 0 || choice == 1) {
                List<Order> list = choice == 0 ? reports.salesByAmount() : reports.ordersByDate();
                reportModel.setDataVector(new Object[0][0],
                        new Object[] { "Order", "Placed", "Status", "Priority", "Area", "Rider", "Total" });
                for (Order o : list) {
                    reportModel.addRow(new Object[] { o.getOrderId(), UI.time(o.getOrderDate()),
                            UI.status(o.getOrderStatus()), UI.priorityName(o.getPriority()),
                            o.getDeliveryArea(), o.getRiderId() == null ? "-" : "#" + o.getRiderId(),
                            UI.money(o.getTotalAmount()) });
                }
            } else if (choice == 2) {
                reportModel.setDataVector(new Object[0][0],
                        new Object[] { "Rank", "Food", "Quantity sold", "Revenue" });
                int rank = 1;
                for (ReportService.ItemStat s : reports.popularItems()) {
                    reportModel.addRow(new Object[] { rank++, s.name, s.quantity, UI.money(s.revenue) });
                }
            } else {
                reportModel.setDataVector(new Object[0][0],
                        new Object[] { "Rank", "Rider", "Delivered", "Failed", "Value delivered" });
                int rank = 1;
                for (ReportService.RiderStat s : reports.riderPerformance()) {
                    reportModel.addRow(new Object[] { rank++, s.name, s.delivered, s.failed, UI.money(s.value) });
                }
            }
        });
    }

    // =====================================================================
    //  ORDER HISTORY
    // =====================================================================

    private JComponent buildHistoryTab() {
        historyOrderId.addActionListener(e -> showHistory());
        JPanel top = UI.flow(new JLabel("Order number:"), historyOrderId,
                UI.primary("Show history", this::showHistory));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(UI.table(historyModel)), BorderLayout.CENTER);
        return panel;
    }

    private void showHistory() {
        UI.run(this, () -> {
            int id;
            try {
                id = Integer.parseInt(historyOrderId.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter the order number (digits only).");
            }
            historyModel.setRowCount(0);
            for (OrderStatusHistory h : AppContext.history.getOrderHistory(id)) {
                historyModel.addRow(new Object[] { UI.time(h.getChangedAt()),
                        h.getOldStatus() == null ? "-" : UI.status(h.getOldStatus()),
                        UI.status(h.getNewStatus()), h.getChangedByRole() });
            }
        });
    }
}
