package com.parcelmanagement.tracking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tracking_status_history")
public class TrackingStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_record_id", nullable = false)
    private TrackingRecord trackingRecord;

    @Column(name = "booking_id", nullable = false, length = 12)
    private String bookingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private TrackingStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private TrackingStatus newStatus;

    @Column(name = "updated_by_user_id", nullable = false, length = 20)
    private String updatedByUserId;

    @Column(name = "updated_by_role", nullable = false, length = 20)
    private String updatedByRole;

    @Column(name = "remarks", length = 255)
    private String remarks;

    @Column(name = "event_timestamp")
    private LocalDateTime eventTimestamp;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public TrackingStatusHistory() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.eventTimestamp == null) {
            this.eventTimestamp = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TrackingRecord getTrackingRecord() { return trackingRecord; }
    public void setTrackingRecord(TrackingRecord trackingRecord) { this.trackingRecord = trackingRecord; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
}
