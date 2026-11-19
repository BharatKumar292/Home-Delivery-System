package rider;

import dsa.DeliveryGraph;
import model.Customer;
import model.Order;
import model.Rider;
import service.AppContext;
import service.DeliveryService;
import ui.UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Rider window: choose who you are, see your assigned deliveries, the shortest
 * route (Dijkstra), and mark an order as picked up / delivered / failed.
 * A rider who finishes goes to the back of the circular queue.
 */
public class RiderDashboard extends JPanel {

    private static class RiderChoice {
        final Rider rider;
        RiderChoice(Rider rider) { this.rider = rider; }
        @Override public String toString() { return rider.getRiderName() + " (#" + rider.getRiderId() + ")"; }
    }

    private final JComboBox<RiderChoice> riderBox = new JComboBox<>();
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultTableModel model =
            UI.model("Order", "Status", "Area", "Customer address", "Total");
    private final JTable table = UI.table(model);
    private final JTextArea detail = new JTextArea(10, 40);
    private List<Order> orders = new ArrayList<>();

    /** Opens the rider window and loads the rider list. */
    public static void showWindow() {
        RiderDashboard d = new RiderDashboard();
        UI.window("Home Delivery System - Rider", d, 960, 600);
        d.load();
    }

    public RiderDashboard() {
        super(new BorderLayout());

        add(UI.banner("Rider", "See your deliveries and update their status"), BorderLayout.NORTH);

        riderBox.addActionListener(e -> refresh());
        JPanel top = UI.flow(new JLabel("I am:"), riderBox,
                UI.button("Refresh", this::refresh), statusLabel);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelected();
        });
        UI.center(table, 0, 1);

        detail.setEditable(false);
        detail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel buttons = UI.flow(
                UI.primary("Picked up", this::pickedUp),
                UI.primary("Delivered", this::delivered),
                UI.button("Delivery failed", this::failed));

        JPanel lower = new JPanel(new BorderLayout());
        lower.add(new JScrollPane(detail), BorderLayout.CENTER);
        lower.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                UI.titled("My deliveries", new JScrollPane(table)),
                UI.titled("Details and route", lower));
        split.setResizeWeight(0.45);

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(top, BorderLayout.NORTH);
        centre.add(split, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);
    }

    /** Loads the rider list. Called after the window is created. */
    public void load() {
        UI.run(this, () -> {
            riderBox.removeAllItems();
            for (Rider r : AppContext.riders.getAllRiders()) riderBox.addItem(new RiderChoice(r));
        });
    }

    private Rider currentRider() {
        RiderChoice choice = (RiderChoice) riderBox.getSelectedItem();
        return choice == null ? null : choice.rider;
    }

    private void refresh() {
        UI.run(this, () -> {
            Rider chosen = currentRider();
            model.setRowCount(0);
            orders = new ArrayList<>();
            detail.setText("");
            if (chosen == null) return;

            Rider rider = AppContext.riders.getRider(chosen.getRiderId());
            statusLabel.setText(rider.getActiveDeliveries() > 0
                    ? "  Status: delivering" : (rider.isAvailability() ? "  Status: free, waiting for work"
                                                                        : "  Status: off duty"));

            orders = AppContext.delivery.getRiderOrders(rider.getRiderId());
            for (Order o : orders) {
                model.addRow(new Object[] { o.getOrderId(), UI.status(o.getOrderStatus()),
                        o.getDeliveryArea(), o.getDeliveryAddress(), UI.money(o.getTotalAmount()) });
            }
            if (!orders.isEmpty()) table.setRowSelectionInterval(0, 0);
        });
    }

    private Order selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            throw new IllegalArgumentException("Select a delivery first.");
        }
        return orders.get(row);
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) return;

        UI.run(this, () -> {
            Order o = orders.get(row);
            Customer c = AppContext.customers.getCustomerById(o.getCustomerId());

            StringBuilder sb = new StringBuilder(UI.orderDetails(o));
            if (c != null) {
                sb.append("\nCustomer: ").append(c.getName()).append("  ").append(c.getPhone()).append("\n");
            }
            DeliveryGraph.Route route = AppContext.map.hasLocation(o.getDeliveryArea())
                    ? AppContext.delivery.routeTo(o.getDeliveryArea()) : null;
            if (route == null) {
                sb.append("\nThis order has no delivery area, so there is no route.\n");
            } else if (route.isReachable()) {
                sb.append("\nShortest route:\n  ").append(route).append("\n");
                sb.append(String.format("  %.1f km, about %d minutes%n", route.getDistanceKm(),
                        DeliveryService.estimateMinutes(route.getDistanceKm())));
            } else {
                sb.append("\nNo open road to this area right now. Ask the admin.\n");
            }
            detail.setText(sb.toString());
            detail.setCaretPosition(0);
        });
    }

    private void pickedUp() {
        UI.run(this, () -> {
            AppContext.delivery.markPickedUp(selectedOrder().getOrderId(), currentRider().getRiderId());
            refresh();
        });
    }

    private void delivered() {
        UI.run(this, () -> {
            Order o = selectedOrder();
            if (!UI.confirm(this, "Mark order #" + o.getOrderId() + " as delivered?")) return;
            AppContext.delivery.markDelivered(o.getOrderId(), currentRider().getRiderId());
            refresh();
            UI.info(this, "Well done! You are back in the queue for the next delivery.");
        });
    }

    private void failed() {
        UI.run(this, () -> {
            Order o = selectedOrder();
            if (!UI.confirm(this, "Mark order #" + o.getOrderId() + " as FAILED?")) return;
            AppContext.delivery.markDeliveryFailed(o.getOrderId(), currentRider().getRiderId());
            refresh();
        });
    }
}
