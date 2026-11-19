package model;

import java.time.LocalDateTime;
import java.util.Set;

public class OrderStatusHistory {

    private static final Set<String> VALID_ROLES = Set.of(
        "CUSTOMER",
        "ADMIN",
        "RIDER",
        "SYSTEM"
    );

    private int historyId;
    private int orderId;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime changedAt;
    private String changedByRole;

    public OrderStatusHistory(int historyId, int orderId,
                              String oldStatus, String newStatus,
                              LocalDateTime changedAt,
                              String changedByRole) {

        this.historyId = historyId;
        this.orderId = orderId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;

        setChangedByRole(changedByRole);
    }

    public int getHistoryId() {
        return historyId;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getChangedByRole() {
        return changedByRole;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public void setChangedByRole(String changedByRole) {

        if (changedByRole == null ||
            !VALID_ROLES.contains(changedByRole)) {
            throw new IllegalArgumentException(
                "Invalid role: " + changedByRole
            );
        }

        this.changedByRole = changedByRole;
    }
}