import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { TrackingService } from '../../../core/services/tracking.service';
import { TrackingStatus } from '../../../core/constants/enums';
import { TrackingResponse } from '../../../core/models/tracking.model';

@Component({
  selector: 'app-delivery-status',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HeaderComponent],
  templateUrl: './delivery-status.component.html',
  styleUrls: ['./delivery-status.component.css']
})
export class DeliveryStatusComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  searchForm!: FormGroup;
  updateForm!: FormGroup;

  currentPackage: TrackingResponse | null = null;
  isLoading = false;
  isUpdating = false;
  errorMessage = '';
  successMessage = '';

  allowedStatuses = [
    TrackingStatus.PICKED_UP,
    TrackingStatus.IN_TRANSIT,
    TrackingStatus.DELIVERED,
    TrackingStatus.RETURNED
  ];

  constructor(
    private fb: FormBuilder,
    private trackingService: TrackingService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.searchForm = this.fb.group({
      bookingId: ['', [Validators.required, Validators.pattern(/^\d{12}$/)]]
    });

    this.updateForm = this.fb.group({
      newStatus: [TrackingStatus.PICKED_UP, [Validators.required]],
      remarks: ['']
    });

    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['bookingId']) {
        this.searchForm.patchValue({ bookingId: params['bookingId'] });
        this.onSearch();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onSearch(): void {
    if (this.searchForm.invalid) {
      this.errorMessage = 'Please enter a valid 12-digit Booking ID.';
      return;
    }

    const bookingId = this.searchForm.value.bookingId.trim();
    this.isLoading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.trackingService.getTrackingStatus(bookingId).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.currentPackage = res.data;
          this.setNextSuggestedStatus(res.data.currentStatus);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Package not found with ID: ' + bookingId;
        this.currentPackage = null;
      }
    });
  }

  private setNextSuggestedStatus(current: TrackingStatus): void {
    switch (current) {
      case TrackingStatus.BOOKED:
        this.updateForm.patchValue({ newStatus: TrackingStatus.PICKED_UP });
        break;
      case TrackingStatus.PICKED_UP:
        this.updateForm.patchValue({ newStatus: TrackingStatus.IN_TRANSIT });
        break;
      case TrackingStatus.IN_TRANSIT:
        this.updateForm.patchValue({ newStatus: TrackingStatus.DELIVERED });
        break;
      default:
        break;
    }
  }

  onUpdateStatus(): void {
    if (!this.currentPackage) {
      return;
    }

    this.isUpdating = true;
    this.errorMessage = '';
    this.successMessage = '';
    const formVal = this.updateForm.value;

    this.trackingService.updateDeliveryStatus(this.currentPackage.bookingId, {
      newStatus: formVal.newStatus,
      remarks: formVal.remarks
    }).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isUpdating = false;
        if (res.success && res.data) {
          this.currentPackage = res.data;
          this.successMessage = `Status successfully updated to ${res.data.currentStatus}!`;
          this.updateForm.get('remarks')?.reset();
          this.setNextSuggestedStatus(res.data.currentStatus);
        }
      },
      error: (err) => {
        this.isUpdating = false;
        this.errorMessage = err.error?.message || 'Failed to update delivery status. Please verify transition rules.';
      }
    });
  }

  getStatusBadge(status: string): string {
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
