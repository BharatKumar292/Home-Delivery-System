package service;

import dao.RiderDAO;
import dsa.CircularQueue;
import model.Rider;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RiderService {

    private final RiderDAO riderDAO = new RiderDAO();
    private final CircularQueue<Integer> freeRiders = new CircularQueue<>(16);

    public synchronized void loadRing() throws SQLException {
        freeRiders.clear();
        for (Rider r : riderDAO.getFreeRiders()) freeRiders.enqueue(r.getRiderId());
    }

    //  ring operations 

    public synchronized Integer peekNextFreeRiderId() {
        return freeRiders.peek();
    }

    public synchronized void takeFromRing(int riderId) {
        Integer front = freeRiders.peek();
        if (front != null && front == riderId) 
            freeRiders.dequeue();
        else 
            freeRiders.remove(riderId);
    }

    public synchronized void returnToRing(int riderId) {
        if (!freeRiders.contains(riderId)) 
            freeRiders.enqueue(riderId);
    }

    public synchronized List<Rider> getRingSnapshot() throws SQLException {
        List<Rider> list = new ArrayList<>();
        for (Integer id : freeRiders.toList()) {
            Rider r = riderDAO.getRiderById(id);
            if (r != null) list.add(r);
        }
        return list;
    }

    public synchronized int freeRiderCount() { return freeRiders.size(); }

    //  normal rider operations 

    public List<Rider> getAllRiders() throws SQLException {
        return riderDAO.getAllRiders();
    }

    public Rider getRider(int riderId) throws SQLException {
        return riderDAO.getRiderById(riderId);
    }

    public synchronized int addRider(String name, String phone, String vehicle)
            throws SQLException {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Rider name is required.");
        }
        if (phone == null || !phone.trim().matches("[0-9+\\- ]{7,15}")) {
            throw new IllegalArgumentException("Phone number must have 7-15 digits.");
        }
        if (vehicle == null || vehicle.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        if (riderDAO.getRiderByPhone(phone.trim()) != null) {
            throw new IllegalArgumentException("This phone number is already used by a rider.");
        }

        int id = riderDAO.addRider(
            new Rider(0, name.trim(), phone.trim(), vehicle.trim(), true, 0));
        if (id > 0) 
            freeRiders.enqueue(id);
        return id;
    }

    // Puts a rider on / off duty. A rider with a delivery cannot go off duty. 
    public synchronized void setOnDuty(int riderId, boolean onDuty) throws SQLException {
        Rider rider = riderDAO.getRiderById(riderId);
        if (rider == null) 
            throw new IllegalArgumentException("Rider not found.");
        if (rider.getActiveDeliveries() > 0) {
            throw new IllegalStateException("This rider still has a delivery.");
        }

        riderDAO.updateAvailability(riderId, onDuty);

        if (onDuty) 
            returnToRing(riderId);
        else 
            freeRiders.remove(riderId);
    }
}
