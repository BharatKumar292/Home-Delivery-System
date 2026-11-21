package model;

public class Rider {

    private int riderId;
    private String riderName;
    private String phone;
    private String vehicleType;
    private boolean availability;
    private int activeDeliveries;

    public Rider(int riderId, String riderName, String phone,
                 String vehicleType, boolean availability,
                 int activeDeliveries) {

        setActiveDeliveries(activeDeliveries);

        this.riderId = riderId;
        this.riderName = riderName;
        this.phone = phone;
        this.vehicleType = vehicleType;
        this.availability = availability;
    }

    public int getRiderId() {
        return riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getPhone() {
        return phone;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public boolean isAvailability() {
        return availability;
    }

    public int getActiveDeliveries() {
        return activeDeliveries;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }

    public void setActiveDeliveries(int activeDeliveries) {
        if (activeDeliveries < 0) {
            throw new IllegalArgumentException(
                "Active deliveries cannot be negative"
            );
        }

        this.activeDeliveries = activeDeliveries;
    }
}
