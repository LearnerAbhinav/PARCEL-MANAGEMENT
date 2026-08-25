import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { BookingService } from '../../../core/services/booking.service';
import { BookingHistoryRow, PagedResponse } from '../../../core/models/booking.model';

@Component({
  selector: 'app-customer-history',
  standalone: true,
  imports: [CommonModule, RouterLink, HeaderComponent],
  templateUrl: './customer-history.component.html',
  styleUrls: ['./customer-history.component.css']
})
export class CustomerHistoryComponent implements OnInit {
  historyPage: PagedResponse<BookingHistoryRow> | null = null;
  currentPage = 0;
  pageSize = 10;
  isLoading = false;
  errorMessage = '';

  constructor(private bookingService: BookingService) {}

  ngOnInit(): void {
    this.loadHistory(0);
  }

  loadHistory(page: number): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.bookingService.getCustomerHistory(page, this.pageSize).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.historyPage = res.data;
          this.currentPage = res.data.page;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Could not load your previous bookings.';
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
      case 'CREATED': return 'badge-secondary';
      case 'CONFIRMED': return 'badge-info';
      case 'PAID': return 'badge-success';
      default: return 'badge-secondary';
    }
  }
}
