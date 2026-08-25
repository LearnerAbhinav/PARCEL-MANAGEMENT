import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { AuthService } from '../../../core/services/auth.service';
import { CustomerService } from '../../../core/services/customer.service';
import { BookingService } from '../../../core/services/booking.service';
import { CustomerProfile } from '../../../core/models/customer.model';
import { BookingHistoryRow } from '../../../core/models/booking.model';

@Component({
  selector: 'app-customer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, HeaderComponent],
  templateUrl: './customer-dashboard.component.html',
  styleUrls: ['./customer-dashboard.component.css']
})
export class CustomerDashboardComponent implements OnInit {

  profile: CustomerProfile | null = null;
  recentBookings: BookingHistoryRow[] = [];
  isLoadingProfile = true;
  isLoadingBookings = true;
  profileError = false;

  constructor(
    public authService: AuthService,
    private customerService: CustomerService,
    private bookingService: BookingService
  ) {}

  ngOnInit(): void {
    this.loadProfile();
    this.loadRecentBookings();
  }

  loadProfile(): void {
    this.isLoadingProfile = true;
    this.customerService.getMyProfile().subscribe({
      next: (response) => {
        this.isLoadingProfile = false;
        if (response.success && response.data) {
          this.profile = response.data;
        }
      },
      error: () => {
        this.isLoadingProfile = false;
        this.profileError = true;
      }
    });
  }

  loadRecentBookings(): void {
    this.isLoadingBookings = true;
    this.bookingService.getCustomerHistory(0, 4).subscribe({
      next: (res) => {
        this.isLoadingBookings = false;
        if (res.success && res.data) {
          this.recentBookings = res.data.content || [];
        }
      },
      error: () => {
        this.isLoadingBookings = false;
      }
    });
  }

  getDisplayName(): string {
    return this.profile?.customerName || this.authService.getCurrentUser()?.userId || 'Customer';
  }

  getDisplayEmail(): string {
    return this.profile?.email || `${this.authService.getCurrentUser()?.userId || 'customer'}@parcelmanagement.internal`;
  }

  getInTransitCount(): number {
    return this.recentBookings.filter(b => b.status === 'IN_TRANSIT').length;
  }

  getDeliveredCount(): number {
    return this.recentBookings.filter(b => b.status === 'DELIVERED').length;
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
