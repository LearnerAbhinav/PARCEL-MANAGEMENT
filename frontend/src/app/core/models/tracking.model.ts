import { TrackingStatus } from '../constants/enums';

export interface TrackingResponse {
  bookingId: string;
  customerId: string;
  receiverName?: string;
  bookingDate?: string;
  currentStatus: TrackingStatus;
  updatedByUserId: string;
  lastUpdatedAt: string;
  history: TrackingHistoryEntry[];
}

export interface TrackingHistoryEntry {
  previousStatus: TrackingStatus | null;
  newStatus: TrackingStatus;
  updatedByUserId: string;
  updatedByRole: string;
  remarks: string;
  eventTimestamp: string;
}

export interface StatusUpdateRequest {
  newStatus: TrackingStatus;
  remarks?: string;
}
