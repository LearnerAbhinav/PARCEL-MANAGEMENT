import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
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
export class OfficerBookingComponent implements OnInit {
  bookingForm!: FormGroup;
  isLoading = false;
  isCalculating = false;
  errorMessage = '';
  successMessage = '';
  createdBookingId = '';
  priceBreakdown: PriceBreakdown | null = null;

  parcelSizes = Object.values(ParcelSize);
  deliverySpeeds = Object.values(DeliverySpeed);
  packagingPreferences = Object.values(PackagingPreference);

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initForm();
  }

  private initForm(): void {
    this.bookingForm = this.fb.group({
      // Sender info (EDITABLE for officer per US-7)
      senderName: ['', [Validators.required, CustomValidators.maxLength(100)]],
      senderAddress: ['', [Validators.required]],
      senderContactDetails: ['', [Validators.required, CustomValidators.maxLength(50)]],

      // Associated customer (optional for walk-in per architecture)
      customerUserId: [''],

      // Receiver info
      receiverName: ['', [Validators.required, CustomValidators.maxLength(100)]],
      receiverAddress: ['', [Validators.required]],
      receiverPinCode: ['', [Validators.required, CustomValidators.maxLength(10)]],
      receiverContactDetails: ['', [Validators.required, CustomValidators.mobileNumber()]],

      // Parcel details
      parcelSize: [ParcelSize.SMALL, [Validators.required]],
      parcelWeight: [1.0, [Validators.required, CustomValidators.positiveWeight()]],
      contentsDescription: [''],

      // Shipping options
      deliverySpeed: [DeliverySpeed.STANDARD, [Validators.required]],
      packagingPreference: [PackagingPreference.STANDARD, [Validators.required]],

      // Date & time selection
      pickupDate: [''],
      pickupTime: [''],
      dropoffDate: [''],
      dropoffTime: [''],

      // Additional services
      insuranceOptedIn: [false],
      trackingOptedIn: [false]
    });

    // Auto-calculate price when options change
    this.bookingForm.valueChanges.subscribe(() => {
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
    }).subscribe({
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

    this.bookingService.createBooking(request).subscribe({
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
}
