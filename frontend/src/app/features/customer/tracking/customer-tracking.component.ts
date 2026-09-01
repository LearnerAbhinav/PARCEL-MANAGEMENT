import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { TrackingService } from '../../../core/services/tracking.service';
import { TrackingResponse } from '../../../core/models/tracking.model';
import { TrackingStatus } from '../../../core/constants/enums';

@Component({
  selector: 'app-customer-tracking',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent],
  templateUrl: './customer-tracking.component.html',
  styleUrls: ['./customer-tracking.component.css']
})
export class CustomerTrackingComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  bookingId: string = '';
  trackingData: TrackingResponse | null = null;
  isLoading = false;
  errorMessage = '';
  hasSearched = false;

  readonly stages = [
    { key: TrackingStatus.BOOKED, label: 'Booked', desc: 'Registration & booking confirmed' },
    { key: TrackingStatus.PICKED_UP, label: 'Picked Up', desc: 'Collected by courier partner' },
    { key: TrackingStatus.IN_TRANSIT, label: 'In Transit', desc: 'En route to sorting facility' },
    { key: TrackingStatus.DELIVERED, label: 'Delivered', desc: 'Successfully delivered to recipient' }
  ];

  constructor(
    private trackingService: TrackingService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['bookingId']) {
        this.bookingId = params['bookingId'];
        this.onSearch();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onSearch(): void {
    const trimmed = this.bookingId.trim();
    if (!trimmed || !/^\d{12}$/.test(trimmed)) {
      this.errorMessage = 'Please enter a valid 12-digit numeric Booking ID.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.hasSearched = true;
    this.trackingData = null;

    this.trackingService.getTrackingStatus(trimmed).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.trackingData = res.data;
        } else {
          this.errorMessage = `No tracking record found for Booking ID: ${trimmed}.`;
        }
      },
      error: (err) => {
        this.isLoading = false;
        if (err.status === 404) {
          this.errorMessage = `No shipment found for Booking ID: ${trimmed}. Please verify the number.`;
        } else if (err.status === 403) {
          this.errorMessage = 'You do not have authorization to view tracking for this booking.';
        } else {
          this.errorMessage = err.error?.message || 'Error connecting to tracking service. Please try again.';
        }
      }
    });
  }

  getStageOrder(status: TrackingStatus | string): number {
    switch (status) {
      case TrackingStatus.BOOKED: return 1;
      case TrackingStatus.PICKED_UP: return 2;
      case TrackingStatus.IN_TRANSIT: return 3;
      case TrackingStatus.DELIVERED: return 4;
      case TrackingStatus.RETURNED: return 4;
      default: return 0;
    }
  }

  isStageCompleted(stageKey: TrackingStatus): boolean {
    if (!this.trackingData) return false;
    const currentOrder = this.getStageOrder(this.trackingData.currentStatus);
    const stageOrder = this.getStageOrder(stageKey);
    return currentOrder > stageOrder || (currentOrder === stageOrder && this.trackingData.currentStatus === TrackingStatus.DELIVERED);
  }

  isStageCurrent(stageKey: TrackingStatus): boolean {
    if (!this.trackingData) return false;
    if (this.trackingData.currentStatus === TrackingStatus.RETURNED && stageKey === TrackingStatus.DELIVERED) {
      return false;
    }
    return this.trackingData.currentStatus === stageKey;
  }

  getHistoryTimestamp(status: TrackingStatus): string | null {
    if (!this.trackingData?.history) return null;
    const entry = this.trackingData.history.find(h => h.newStatus === status);
    return entry ? entry.eventTimestamp : null;
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'BOOKED': return 'badge-secondary';
      case 'PICKED_UP': return 'badge-info';
      case 'IN_TRANSIT': return 'badge-warning';
      case 'DELIVERED': return 'badge-success';
      case 'RETURNED': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }
}
