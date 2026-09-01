import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { BookingService } from '../../../core/services/booking.service';
import { BookingResponse, PickupScheduleResponse } from '../../../core/models/booking.model';
import { CustomValidators } from '../../../core/validators/custom-validators';

@Component({
  selector: 'app-pickup-scheduling',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HeaderComponent],
  templateUrl: './pickup-scheduling.component.html',
  styleUrls: ['./pickup-scheduling.component.css']
})
export class PickupSchedulingComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  searchForm!: FormGroup;
  scheduleForm!: FormGroup;

  bookingDetails: BookingResponse | null = null;
  existingSchedule: PickupScheduleResponse | null = null;
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  successMessage = '';

  // Today's date for min attribute binding
  todayDate: string;

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private route: ActivatedRoute
  ) {
    this.todayDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    this.searchForm = this.fb.group({
      bookingId: ['', [Validators.required, Validators.pattern(/^\d{12}$/)]]
    });

    this.scheduleForm = this.fb.group({
      scheduledDate: ['', [Validators.required, CustomValidators.futureDate()]],
      scheduledTime: ['', [Validators.required]]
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

    this.bookingService.getBooking(bookingId).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.bookingDetails = res.data;
          this.checkExistingSchedule(bookingId);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Booking not found with ID: ' + bookingId;
        this.bookingDetails = null;
      }
    });
  }

  private checkExistingSchedule(bookingId: string): void {
    this.bookingService.getPickupSchedule(bookingId).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.existingSchedule = res.data;
          this.scheduleForm.patchValue({
            scheduledDate: res.data.scheduledDate,
            scheduledTime: res.data.scheduledTime
          });
        }
      },
      error: () => {
        this.existingSchedule = null;
      }
    });
  }

  onSaveSchedule(): void {
    if (this.scheduleForm.invalid || !this.bookingDetails) {
      this.scheduleForm.markAllAsTouched();
      this.errorMessage = 'Please provide a valid pickup date (today or later) and time.';
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.successMessage = '';
    const formVal = this.scheduleForm.value;

    this.bookingService.schedulePickup({
      bookingId: this.bookingDetails.bookingId,
      scheduledDate: formVal.scheduledDate,
      scheduledTime: formVal.scheduledTime
    }).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isSaving = false;
        if (res.success && res.data) {
          this.existingSchedule = res.data;
          this.successMessage = 'Pickup scheduled successfully for ' + res.data.scheduledDate + ' at ' + res.data.scheduledTime;
        }
      },
      error: (err) => {
        this.isSaving = false;
        this.errorMessage = err.error?.message || 'Failed to save pickup schedule. Please try again.';
      }
    });
  }
}
