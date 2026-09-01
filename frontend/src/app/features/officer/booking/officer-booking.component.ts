import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { BookingService } from '../../../core/services/booking.service';
import { DeliverySpeed, PackagingPreference, ParcelSize } from '../../../core/constants/enums';
import { PriceBreakdown } from '../../../core/models/booking.model';
import { CustomValidators } from '../../../core/validators/custom-validators';

@Component({
  selector: 'app-officer-booking',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, HeaderComponent],
  templateUrl: './officer-booking.component.html',
  styleUrls: ['./officer-booking.component.css']
})
export class OfficerBookingComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  bookingForm!: FormGroup;
  isLoading = false;
  isCalculating = false;
  errorMessage = '';
  successMessage = '';
  createdBookingId = '';
  priceBreakdown: PriceBreakdown | null = null;

  // Today's date for min attribute binding
  todayDate: string;

  parcelSizes = Object.values(ParcelSize);
  deliverySpeeds = Object.values(DeliverySpeed);
  packagingPreferences = Object.values(PackagingPreference);

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private router: Router
  ) {
    this.todayDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    this.initForm();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private initForm(): void {
    this.bookingForm = this.fb.group({
      // Sender info (EDITABLE for officer per US-7)
      senderName: ['', [Validators.required, CustomValidators.maxLength(100), CustomValidators.alphabeticName()]],
      senderAddress: ['', [Validators.required, CustomValidators.maxLength(200), CustomValidators.validAddress()]],
      senderContactDetails: ['', [Validators.required, CustomValidators.maxLength(50), CustomValidators.mobileNumber()]],

      // Associated customer (optional for walk-in per architecture)
      customerUserId: ['', [CustomValidators.maxLength(20)]],

      // Receiver info
      receiverName: ['', [Validators.required, CustomValidators.maxLength(100), CustomValidators.alphabeticName()]],
      receiverAddress: ['', [Validators.required, CustomValidators.maxLength(200), CustomValidators.validAddress()]],
      receiverPinCode: ['', [Validators.required, CustomValidators.maxLength(10), CustomValidators.pinCode()]],
      receiverContactDetails: ['', [Validators.required, CustomValidators.mobileNumber()]],

      // Parcel details
      parcelSize: [ParcelSize.SMALL, [Validators.required]],
      parcelWeight: [1.0, [Validators.required, CustomValidators.positiveWeight(), Validators.max(500)]],
      contentsDescription: ['', [CustomValidators.maxLength(500)]],

      // Shipping options
      deliverySpeed: [DeliverySpeed.STANDARD, [Validators.required]],
      packagingPreference: [PackagingPreference.STANDARD, [Validators.required]],

      // Date & time selection — with future date validation
      pickupDate: ['', [CustomValidators.futureDate(), CustomValidators.maxFutureDate(365)]],
      pickupTime: [''],
      dropoffDate: ['', [CustomValidators.futureDate(), CustomValidators.maxFutureDate(365)]],
      dropoffTime: [''],

      // Additional services
      insuranceOptedIn: [false],
      trackingOptedIn: [false]
    });

    // Debounced price calculation to prevent API flooding
    this.bookingForm.valueChanges.pipe(
      debounceTime(500),
      distinctUntilChanged((prev, curr) => {
        return prev.parcelSize === curr.parcelSize &&
               prev.parcelWeight === curr.parcelWeight &&
               prev.deliverySpeed === curr.deliverySpeed &&
               prev.packagingPreference === curr.packagingPreference &&
               prev.insuranceOptedIn === curr.insuranceOptedIn &&
               prev.trackingOptedIn === curr.trackingOptedIn;
      }),
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.calculatePrice();
    });

    this.calculatePrice();
  }

  calculatePrice(): void {
    const formVal = this.bookingForm.getRawValue();
    if (!formVal.parcelSize || !formVal.parcelWeight || formVal.parcelWeight <= 0) {
      return;
    }

    this.isCalculating = true;
    this.bookingService.calculatePrice({
      parcelSize: formVal.parcelSize,
      parcelWeight: Number(formVal.parcelWeight),
      deliverySpeed: formVal.deliverySpeed,
      packagingPreference: formVal.packagingPreference,
      insuranceOptedIn: formVal.insuranceOptedIn,
      trackingOptedIn: formVal.trackingOptedIn
    }).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isCalculating = false;
        if (res.success && res.data) {
          this.priceBreakdown = res.data;
        }
      },
      error: () => {
        this.isCalculating = false;
      }
    });
  }

  onSubmit(): void {
    if (this.bookingForm.invalid) {
      this.bookingForm.markAllAsTouched();
      this.errorMessage = 'Please complete all required fields correctly.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.successMessage = '';
    const formVal = this.bookingForm.getRawValue();

    const request = {
      sender: {
        name: formVal.senderName,
        address: formVal.senderAddress,
        contactDetails: formVal.senderContactDetails
      },
      receiver: {
        name: formVal.receiverName,
        address: formVal.receiverAddress,
        pinCode: formVal.receiverPinCode,
        contactDetails: formVal.receiverContactDetails
      },
      parcelSize: formVal.parcelSize,
      parcelWeight: Number(formVal.parcelWeight),
      contentsDescription: formVal.contentsDescription,
      deliverySpeed: formVal.deliverySpeed,
      packagingPreference: formVal.packagingPreference,
      pickupDate: formVal.pickupDate || undefined,
      pickupTime: formVal.pickupTime || undefined,
      dropoffDate: formVal.dropoffDate || undefined,
      dropoffTime: formVal.dropoffTime || undefined,
      insuranceOptedIn: formVal.insuranceOptedIn,
      trackingOptedIn: formVal.trackingOptedIn,
      customerUserId: formVal.customerUserId || undefined
    };

    this.bookingService.createBooking(request).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.createdBookingId = res.data.bookingId;
          this.successMessage = `Officer Booking Created Successfully! Booking ID: ${res.data.bookingId}`;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Failed to create officer booking. Please try again.';
      }
    });
  }

  onNumberInput(event: any, controlName: string): void {
    const input = event.target;
    const sanitized = input.value.replace(/[^0-9]/g, '');
    this.bookingForm.get(controlName)?.setValue(sanitized, { emitEvent: false });
    input.value = sanitized;
  }
}
