package service;

import dao.OrderDAO;
import dao.RiderDAO;
import dsa.HashTable;
import dsa.Sorter;
import model.Order;
import model.OrderItem;
import model.Rider;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reports. Counting is done with our own hash table and the results are
 * sorted with our own merge sort / quick sort (see dsa.Sorter).
 */
public class ReportService {

    public static class ItemStat {
        public final int foodId;
        public final String name;
        public int quantity;
        public BigDecimal revenue = BigDecimal.ZERO;

        ItemStat(int foodId, String name) {
            this.foodId = foodId;
            this.name = name;
        }
    }

    public static class RiderStat {
        public final int riderId;
        public final String name;
        public int delivered;
        public int failed;
        public BigDecimal value = BigDecimal.ZERO;

        RiderStat(int riderId, String name) {
            this.riderId = riderId;
            this.name = name;
        }
    }

    private final OrderDAO orderDAO = new OrderDAO();
    private final RiderDAO riderDAO = new RiderDAO();

    /** Delivered orders, biggest total first (merge sort). */
    public List<Order> salesByAmount() throws SQLException {
        List<Order> delivered = new ArrayList<>();
        for (Order o : orderDAO.getAllOrders()) {
            if (o.getOrderStatus().equals("DELIVERED")) delivered.add(o);
        }
        return Sorter.mergeSorted(delivered,
            (a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));
    }

    /** Every order, oldest first (merge sort is stable, so equal dates keep their order). */
    public List<Order> ordersByDate() throws SQLException {
        return Sorter.mergeSorted(orderDAO.getAllOrders(), (a, b) -> {
            if (a.getOrderDate() == null || b.getOrderDate() == null) {
                return Integer.compare(a.getOrderId(), b.getOrderId());
            }
            int c = a.getOrderDate().compareTo(b.getOrderDate());
            return c != 0 ? c : Integer.compare(a.getOrderId(), b.getOrderId());
        });
    }

    /** Food items by quantity sold (delivered orders), most popular first (quick sort). */
    public List<ItemStat> popularItems() throws SQLException {
        HashTable<Integer, ItemStat> stats = new HashTable<>();

        for (Order o : orderDAO.getAllOrders()) {
            if (!o.getOrderStatus().equals("DELIVERED")) continue;

            for (OrderItem item : o.getItems()) {
                ItemStat stat = stats.get(item.getFoodId());
                if (stat == null) {
                    stat = new ItemStat(item.getFoodId(), item.getFoodName());
                    stats.put(item.getFoodId(), stat);
                }
                stat.quantity += item.getQuantity();
                stat.revenue = stat.revenue.add(item.getSubtotal());
            }
        }

        List<ItemStat> list = new ArrayList<>();
        stats.forEach(e -> list.add(e.getValue()));

        return Sorter.quickSorted(list, (a, b) -> {
            int c = Integer.compare(b.quantity, a.quantity);
            return c != 0 ? c : a.name.compareToIgnoreCase(b.name);
        });
    }

    /** Riders by number of delivered orders, best first (quick sort). */
    public List<RiderStat> riderPerformance() throws SQLException {
        HashTable<Integer, RiderStat> stats = new HashTable<>();
        for (Rider r : riderDAO.getAllRiders()) {
            stats.put(r.getRiderId(), new RiderStat(r.getRiderId(), r.getRiderName()));
        }

        for (Order o : orderDAO.getAllOrders()) {
            if (o.getRiderId() == null) continue;
            RiderStat stat = stats.get(o.getRiderId());
            if (stat == null) continue;

            if (o.getOrderStatus().equals("DELIVERED")) {
                stat.delivered++;
                stat.value = stat.value.add(o.getTotalAmount());
            } else if (o.getOrderStatus().equals("DELIVERY_FAILED")) {
                stat.failed++;
            }
        }

        List<RiderStat> list = new ArrayList<>();
        stats.forEach(e -> list.add(e.getValue()));

        return Sorter.quickSorted(list, (a, b) -> {
            int c = Integer.compare(b.delivered, a.delivered);
            return c != 0 ? c : a.name.compareToIgnoreCase(b.name);
        });
    }

    public BigDecimal totalRevenue() throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        for (Order o : orderDAO.getAllOrders()) {
            if (o.getOrderStatus().equals("DELIVERED")) total = total.add(o.getTotalAmount());
        }
        return total;
    }
}
