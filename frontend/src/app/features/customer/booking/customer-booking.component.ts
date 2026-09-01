import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { CustomerService } from '../../../core/services/customer.service';
import { BookingService } from '../../../core/services/booking.service';
import { DeliverySpeed, PackagingPreference, ParcelSize } from '../../../core/constants/enums';
import { PriceBreakdown } from '../../../core/models/booking.model';
import { CustomValidators } from '../../../core/validators/custom-validators';

@Component({
  selector: 'app-customer-booking',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HeaderComponent],
  templateUrl: './customer-booking.component.html',
  styleUrls: ['./customer-booking.component.css']
})
export class CustomerBookingComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  bookingForm!: FormGroup;
  isLoading = false;
  isCalculating = false;
  errorMessage = '';
  priceBreakdown: PriceBreakdown | null = null;
  
  // Stepper state
  currentStep = 1;
  maxSteps = 4;

  // Today's date for min attribute binding
  todayDate: string;

  parcelSizes = Object.values(ParcelSize);
  deliverySpeeds = Object.values(DeliverySpeed);
  packagingPreferences = Object.values(PackagingPreference);

  constructor(
    private fb: FormBuilder,
    private customerService: CustomerService,
    private bookingService: BookingService,
    private router: Router
  ) {
    this.todayDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    this.initForm();
    this.loadSenderProfile();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private initForm(): void {
    this.bookingForm = this.fb.group({
      // Sender info (read-only for customer)
      senderName: [{ value: '', disabled: true }, [Validators.required, CustomValidators.maxLength(100), CustomValidators.alphabeticName()]],
      senderAddress: [{ value: '', disabled: true }, [Validators.required, CustomValidators.validAddress()]],
      senderContactDetails: [{ value: '', disabled: true }, [Validators.required, CustomValidators.maxLength(50), CustomValidators.mobileNumber()]],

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
        // Only recalculate when price-relevant fields change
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
  }

  private loadSenderProfile(): void {
    this.isLoading = true;
    this.customerService.getMyProfile().pipe(takeUntil(this.destroy$)).subscribe({
      next: (response) => {
        this.isLoading = false;
        if (response.success && response.data) {
          const profile = response.data;
          this.bookingForm.patchValue({
            senderName: profile.customerName,
            senderAddress: profile.address + (profile.zipCode ? ', ' + profile.zipCode : ''),
            senderContactDetails: profile.mobileNumber
          });
          this.calculatePrice();
        }
      },
      error: () => {
        this.isLoading = false;
        this.errorMessage = 'Could not load your sender profile.';
      }
    });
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

  // Wizard Navigation
  nextStep(): void {
    if (this.currentStep < this.maxSteps) {
      // Basic validation check before moving next
      if (this.currentStep === 1) {
        if (this.bookingForm.get('receiverName')?.invalid || this.bookingForm.get('receiverContactDetails')?.invalid || this.bookingForm.get('receiverAddress')?.invalid || this.bookingForm.get('receiverPinCode')?.invalid) {
           this.bookingForm.markAllAsTouched();
           return;
        }
      } else if (this.currentStep === 2) {
        if (this.bookingForm.get('parcelSize')?.invalid || this.bookingForm.get('parcelWeight')?.invalid) {
           this.bookingForm.markAllAsTouched();
           return;
        }
      } else if (this.currentStep === 3) {
        if (this.bookingForm.get('deliverySpeed')?.invalid || this.bookingForm.get('packagingPreference')?.invalid || this.bookingForm.get('pickupDate')?.invalid || this.bookingForm.get('dropoffDate')?.invalid) {
            this.bookingForm.markAllAsTouched();
            return;
        }
        
        const pickupDate = this.bookingForm.get('pickupDate')?.value;
        const dropoffDate = this.bookingForm.get('dropoffDate')?.value;
        if (pickupDate && dropoffDate) {
          if (new Date(dropoffDate) < new Date(pickupDate)) {
             this.errorMessage = 'Dropoff date cannot be earlier than pickup date.';
             return;
          }
        }
        this.errorMessage = '';
      }
      
      this.currentStep++;
      if (this.currentStep === 4) {
        this.calculatePrice(); // Ensure price is fresh for checkout
      }
    }
  }

  prevStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  onSubmit(): void {
    if (this.bookingForm.invalid) {
      this.bookingForm.markAllAsTouched();
      this.errorMessage = 'Please complete all required fields correctly.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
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
      trackingOptedIn: formVal.trackingOptedIn
    };

    this.bookingService.createBooking(request).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          // Navigate to Payment page (US-8) with booking data
          this.router.navigate(['/customer/payment'], {
            queryParams: {
              bookingId: res.data.bookingId
            }
          });
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Failed to create booking. Please try again.';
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
