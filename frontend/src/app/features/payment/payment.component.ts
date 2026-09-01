import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { HeaderComponent } from '../../shared/components/header/header.component';
import { PaymentService } from '../../core/services/payment.service';
import { BookingService } from '../../core/services/booking.service';
import { PaymentMode } from '../../core/constants/enums';
import { CustomValidators } from '../../core/validators/custom-validators';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, HeaderComponent],
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css']
})
export class PaymentComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  bookingId = '';
  billAmount = 0.00;
  selectedMode: PaymentMode = PaymentMode.CREDIT;
  isCardEntryStep = false;
  isLoadingAmount = false;

  paymentForm!: FormGroup;
  isLoading = false;
  errorMessage = '';
  successMessage = '';

  paymentModes = [
    { label: 'Credit Card', value: PaymentMode.CREDIT },
    { label: 'Debit Card', value: PaymentMode.DEBIT }
  ];

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private paymentService: PaymentService,
    private bookingService: BookingService
  ) {}

  ngOnInit(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['bookingId']) {
        this.bookingId = params['bookingId'];
        // SECURITY: Fetch the actual amount from the server instead of trusting URL params
        this.fetchBookingAmount(this.bookingId);
      }
    });

    this.initPaymentForm();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /**
   * Fetches the actual booking amount from the backend to prevent URL tampering.
   * The amount query param is ignored for security; only the server-side amount is used.
   */
  private fetchBookingAmount(bookingId: string): void {
    this.isLoadingAmount = true;
    this.bookingService.getBooking(bookingId).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoadingAmount = false;
        if (res.success && res.data && res.data.priceBreakdown) {
          this.billAmount = res.data.priceBreakdown.totalCost;
        } else {
          this.errorMessage = 'Could not retrieve booking details. Please try again.';
        }
      },
      error: (err) => {
        this.isLoadingAmount = false;
        this.errorMessage = err.error?.message || 'Failed to load booking amount. Please go back and try again.';
      }
    });
  }

  private initPaymentForm(): void {
    this.paymentForm = this.fb.group({
      paymentMode: [PaymentMode.CREDIT, [Validators.required]],
      cardNumber: ['', [Validators.required, CustomValidators.cardNumber()]],
      cardHolderName: ['', [Validators.required, CustomValidators.maxLength(100), Validators.pattern(/^[a-zA-Z\s]+$/)]],
      expiryDate: ['', [Validators.required, CustomValidators.expiryDate()]],
      cvv: ['', [Validators.required, CustomValidators.cvv()]]
    });
  }

  onProceedToCardEntry(): void {
    this.selectedMode = this.paymentForm.get('paymentMode')?.value;
    this.isCardEntryStep = true;
  }

  onBackToHome(): void {
    // US-8: "Back to Home — On Clicking, it should redirect to booking service page"
    this.router.navigate(['/customer/booking']);
  }

  onNumberInput(event: any, controlName: string): void {
    const input = event.target;
    const sanitized = input.value.replace(/[^0-9]/g, '');
    this.paymentForm.get(controlName)?.setValue(sanitized, { emitEvent: false });
    input.value = sanitized;
  }

  onBackToModeSelect(): void {
    this.isCardEntryStep = false;
  }

  onMakePayment(): void {
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      this.errorMessage = 'Please provide valid card details (16-digit card, valid MM/YY expiry, 3-digit CVV).';
      return;
    }

    if (this.billAmount <= 0) {
      this.errorMessage = 'Invalid billing amount. Please go back and rebook.';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    const formVal = this.paymentForm.value;

    const request = {
      bookingId: this.bookingId,
      amount: this.billAmount,
      paymentMode: formVal.paymentMode,
      cardNumber: formVal.cardNumber.replace(/\s+/g, ''),
      cardHolderName: formVal.cardHolderName,
      expiryDate: formVal.expiryDate,
      cvv: formVal.cvv,
      idempotencyKey: 'pay_' + this.bookingId + '_' + Date.now()
    };

    this.paymentService.processPayment(request).pipe(takeUntil(this.destroy$)).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success) {
          this.successMessage = `Payment Successful! Booking ID: ${this.bookingId}`;
          // Redirect to Invoice page (US-9) after 1.5 seconds
          setTimeout(() => {
            this.router.navigate(['/customer/invoice', this.bookingId]);
          }, 1500);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Payment processing failed. Please check details and try again.';
      }
    });
  }
}
