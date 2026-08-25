package com.parcelmanagement.tracking.dto;

import com.parcelmanagement.tracking.model.TrackingStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {
    @NotNull(message = "New status is required")
    private TrackingStatus newStatus;

    private String remarks;

    public TrackingStatus getNewStatus() { return newStatus; }
    public void setNewStatus(TrackingStatus newStatus) { this.newStatus = newStatus; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
