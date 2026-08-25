import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { TrackingService } from '../../../core/services/tracking.service';
import { TrackingResponse } from '../../../core/models/tracking.model';

@Component({
  selector: 'app-officer-tracking',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, HeaderComponent],
  templateUrl: './officer-tracking.component.html',
  styleUrls: ['./officer-tracking.component.css']
})
export class OfficerTrackingComponent implements OnInit {
  bookingIdSearch = '';
  customerIdSearch = '';
  packages: TrackingResponse[] = [];
  isLoading = false;
  errorMessage = '';

  constructor(private trackingService: TrackingService) {}

  ngOnInit(): void {
    this.loadAllShipped();
  }

  loadAllShipped(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.trackingService.getAllShippedPackages().subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.packages = res.data;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Failed to load shipped packages.';
      }
    });
  }

  onSearch(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.trackingService.searchPackages(this.bookingIdSearch, this.customerIdSearch).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.packages = res.data;
          if (this.packages.length === 0) {
            this.errorMessage = 'No packages found matching the search criteria.';
          }
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Search failed.';
      }
    });
  }

  onReset(): void {
    this.bookingIdSearch = '';
    this.customerIdSearch = '';
    this.loadAllShipped();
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
