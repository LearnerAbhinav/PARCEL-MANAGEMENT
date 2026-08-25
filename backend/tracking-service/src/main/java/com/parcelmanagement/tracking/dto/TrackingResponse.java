package com.parcelmanagement.tracking.dto;

import com.parcelmanagement.tracking.model.TrackingStatus;
import java.time.LocalDateTime;
import java.util.List;

public class TrackingResponse {

    private String bookingId;
    private String customerId;
    private String receiverName;
    private LocalDateTime bookingDate;
    private TrackingStatus currentStatus;
    private String updatedByUserId;
    private LocalDateTime lastUpdatedAt;
    private List<StatusHistoryEntry> history;

    public TrackingResponse() {}

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public TrackingStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(TrackingStatus currentStatus) { this.currentStatus = currentStatus; }

    public String getUpdatedByUserId() { return updatedByUserId; }
    public void setUpdatedByUserId(String updatedByUserId) { this.updatedByUserId = updatedByUserId; }

    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) { this.lastUpdatedAt = lastUpdatedAt; }

    public List<StatusHistoryEntry> getHistory() { return history; }
    public void setHistory(List<StatusHistoryEntry> history) { this.history = history; }

    public static class StatusHistoryEntry {
        private TrackingStatus previousStatus;
        private TrackingStatus newStatus;
        private String updatedByUserId;
        private String updatedByRole;
        private String remarks;
        private LocalDateTime eventTimestamp;

        public StatusHistoryEntry() {}

        public TrackingStatus getPreviousStatus() { return previousStatus; }
        public void setPreviousStatus(TrackingStatus previousStatus) { this.previousStatus = previousStatus; }

        public TrackingStatus getNewStatus() { return newStatus; }
        public void setNewStatus(TrackingStatus newStatus) { this.newStatus = newStatus; }

        public String getUpdatedByUserId() { return updatedByUserId; }
        public void setUpdatedByUserId(String updatedByUserId) { this.updatedByUserId = updatedByUserId; }

        public String getUpdatedByRole() { return updatedByRole; }
        public void setUpdatedByRole(String updatedByRole) { this.updatedByRole = updatedByRole; }

        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }

        public LocalDateTime getEventTimestamp() { return eventTimestamp; }
        public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    }
}
