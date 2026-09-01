import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { BookingService } from '../../../core/services/booking.service';
import { BookingHistoryRow, PagedResponse } from '../../../core/models/booking.model';
import { CustomValidators } from '../../../core/validators/custom-validators';
import { TrackingService } from '../../../core/services/tracking.service';
import { TrackingResponse } from '../../../core/models/tracking.model';

@Component({
  selector: 'app-officer-history',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, HeaderComponent],
  templateUrl: './officer-history.component.html',
  styleUrls: ['./officer-history.component.css']
})
export class OfficerHistoryComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  filterForm!: FormGroup;
  historyPage: PagedResponse<BookingHistoryRow> | null = null;
  currentPage = 0;
  pageSize = 10;
  isLoading = false;
  errorMessage = '';
  hasSearched = false;

  // Timeline Modal State
  selectedTimeline: TrackingResponse | null = null;
  isTimelineLoading = false;
  timelineErrorMessage = '';

  // Today's date for max attribute on end date
  todayDate: string;

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private trackingService: TrackingService
  ) {
    this.todayDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    const today = new Date().toISOString().split('T')[0];
    const thirtyDaysAgo = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];

    this.filterForm = this.fb.group({
      customerId: ['', [Validators.required]],
      startDate: [thirtyDaysAgo, [Validators.required, CustomValidators.maxToday()]],
      endDate: [today, [Validators.required, CustomValidators.maxToday()]]
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onSearch(): void {
    if (this.filterForm.invalid) {
      this.filterForm.markAllAsTouched();
      this.errorMessage = 'Please provide Customer ID, Start Date, and End Date.';
      return;
    }

    const formVal = this.filterForm.value;
    if (new Date(formVal.startDate) > new Date(formVal.endDate)) {
      this.errorMessage = 'Start Date must be before or equal to End Date.';
      return;
    }

    this.hasSearched = true;
    this.loadHistory(0);
  }

  loadHistory(page: number): void {
    this.isLoading = true;
    this.errorMessage = '';
    const formVal = this.filterForm.value;

    this.bookingService.getOfficerHistory(
      formVal.customerId.trim(),
      formVal.startDate,
      formVal.endDate,
      page,
      this.pageSize
    ).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.historyPage = res.data;
          this.currentPage = res.data.page;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Failed to search booking history.';
        this.historyPage = null;
      }
    });
  }

  onPrevious(): void {
    if (this.historyPage && this.historyPage.hasPrevious) {
      this.loadHistory(this.currentPage - 1);
    }
  }

  onNext(): void {
    if (this.historyPage && this.historyPage.hasNext) {
      this.loadHistory(this.currentPage + 1);
    }
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'BOOKED': return 'badge-secondary';
      case 'PICKED_UP': return 'badge-info';
      case 'IN_TRANSIT': return 'badge-warning';
      case 'DELIVERED': return 'badge-success';
      case 'RETURNED': return 'badge-danger';
      default: return 'badge-secondary';
    }
  }

  openTimeline(bookingId: string): void {
    this.isTimelineLoading = true;
    this.timelineErrorMessage = '';
    this.selectedTimeline = null;
    
    this.trackingService.getTrackingStatus(bookingId).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isTimelineLoading = false;
        if (res.success && res.data) {
          this.selectedTimeline = res.data;
        } else {
          this.timelineErrorMessage = 'Timeline not found.';
        }
      },
      error: (err) => {
        this.isTimelineLoading = false;
        this.timelineErrorMessage = err.error?.message || 'Failed to fetch timeline.';
      }
    });
  }

  closeTimeline(): void {
    this.selectedTimeline = null;
    this.timelineErrorMessage = '';
  }
}
