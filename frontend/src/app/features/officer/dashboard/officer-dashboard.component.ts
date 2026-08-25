import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { AuthService } from '../../../core/services/auth.service';
import { TrackingService } from '../../../core/services/tracking.service';
import { TrackingResponse } from '../../../core/models/tracking.model';

@Component({
  selector: 'app-officer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, HeaderComponent],
  templateUrl: './officer-dashboard.component.html',
  styleUrls: ['./officer-dashboard.component.css']
})
export class OfficerDashboardComponent implements OnInit {
  recentPackages: TrackingResponse[] = [];
  isLoading = false;

  constructor(
    public authService: AuthService,
    private trackingService: TrackingService
  ) {}

  ngOnInit(): void {
    this.loadRecentShipped();
  }

  private loadRecentShipped(): void {
    this.isLoading = true;
    this.trackingService.getAllShippedPackages().subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.recentPackages = res.data.slice(0, 5);
        }
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  getInTransitCount(): number {
    return this.recentPackages.filter(p => p.currentStatus === 'IN_TRANSIT').length;
  }

  getAwaitingPickupCount(): number {
    return this.recentPackages.filter(p => p.currentStatus === 'BOOKED').length;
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
