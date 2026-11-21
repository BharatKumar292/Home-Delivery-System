package service;

import dsa.DeliveryGraph;

import java.sql.SQLException;

/**
 * Holds the one shared set of services. The Customer, Admin and Rider windows all
 * use the same objects, so they all see the same queues and rider ring.
 */
public final class AppContext {

    public static final CustomerService customers = new CustomerService();
    public static final MenuService menu = new MenuService();
    public static final OrderService orders = new OrderService();
    public static final OrderStatusHistoryService history = new OrderStatusHistoryService();
    public static final RiderService riders = new RiderService();
    public static final ReportService reports = new ReportService();

    public static final DeliveryGraph map = CityMap.createDefault();
    public static final DeliveryService delivery =
            new DeliveryService(orders, riders, menu, map);

    private AppContext() { }

    /** Loads the menu, rider ring and waiting orders from the database. */
    public static void start() throws SQLException {
        menu.reload();
        delivery.loadFromDatabase();
    }
}
