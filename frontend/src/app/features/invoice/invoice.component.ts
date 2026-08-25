import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HeaderComponent } from '../../shared/components/header/header.component';
import { BookingService } from '../../core/services/booking.service';
import { InvoiceResponse } from '../../core/models/booking.model';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-invoice',
  standalone: true,
  imports: [CommonModule, RouterLink, HeaderComponent],
  templateUrl: './invoice.component.html',
  styleUrls: ['./invoice.component.css']
})
export class InvoiceComponent implements OnInit {
  bookingId = '';
  invoice: InvoiceResponse | null = null;
  isLoading = false;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private bookingService: BookingService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.bookingId = params['bookingId'];
      if (this.bookingId) {
        this.loadInvoice(this.bookingId);
      }
    });
  }

  loadInvoice(bookingId: string): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.bookingService.getInvoice(bookingId).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.invoice = res.data;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Failed to load invoice details.';
      }
    });
  }

  onPrint(): void {
    window.print();
  }
}
