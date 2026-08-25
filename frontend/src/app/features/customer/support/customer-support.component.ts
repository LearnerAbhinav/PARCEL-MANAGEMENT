import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HeaderComponent } from '../../../shared/components/header/header.component';
import { CustomerService } from '../../../core/services/customer.service';
import { SupportContact } from '../../../core/models/customer.model';

@Component({
  selector: 'app-customer-support',
  standalone: true,
  imports: [CommonModule, HeaderComponent],
  templateUrl: './customer-support.component.html',
  styleUrls: ['./customer-support.component.css']
})
export class CustomerSupportComponent implements OnInit {
  contact: SupportContact | null = null;
  isLoading = false;
  errorMessage = '';

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadSupportInfo();
  }

  private loadSupportInfo(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.customerService.getSupportContact().subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.success && res.data) {
          this.contact = res.data;
        } else {
          this.errorMessage = 'Support contact details are currently unavailable.';
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Support contact information is currently unavailable. Please try again later.';
      }
    });
  }
}
