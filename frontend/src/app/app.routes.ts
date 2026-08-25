import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { Role } from './core/constants/enums';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/login',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },

  // Customer Routes (US-4, US-6, US-8, US-9, US-10, US-14, US-15)
  {
    path: 'customer',
    canActivate: [authGuard, roleGuard],
    data: { role: Role.CUSTOMER },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/customer/dashboard/customer-dashboard.component').then(m => m.CustomerDashboardComponent)
      },
      {
        path: 'booking',
        loadComponent: () => import('./features/customer/booking/customer-booking.component').then(m => m.CustomerBookingComponent)
      },
      {
        path: 'tracking',
        loadComponent: () => import('./features/customer/tracking/customer-tracking.component').then(m => m.CustomerTrackingComponent)
      },
      {
        path: 'history',
        loadComponent: () => import('./features/customer/history/customer-history.component').then(m => m.CustomerHistoryComponent)
      },
      {
        path: 'support',
        loadComponent: () => import('./features/customer/support/customer-support.component').then(m => m.CustomerSupportComponent)
      },
      {
        path: 'payment',
        loadComponent: () => import('./features/payment/payment.component').then(m => m.PaymentComponent)
      },
      {
        path: 'invoice/:bookingId',
        loadComponent: () => import('./features/invoice/invoice.component').then(m => m.InvoiceComponent)
      },
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      }
    ]
  },

  // Officer Routes (US-5, US-7, US-9, US-11, US-12, US-13, US-16)
  {
    path: 'officer',
    canActivate: [authGuard, roleGuard],
    data: { role: Role.OFFICER },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/officer/dashboard/officer-dashboard.component').then(m => m.OfficerDashboardComponent)
      },
      {
        path: 'booking',
        loadComponent: () => import('./features/officer/booking/officer-booking.component').then(m => m.OfficerBookingComponent)
      },
      {
        path: 'tracking',
        loadComponent: () => import('./features/officer/tracking/officer-tracking.component').then(m => m.OfficerTrackingComponent)
      },
      {
        path: 'delivery-status',
        loadComponent: () => import('./features/officer/delivery-status/delivery-status.component').then(m => m.DeliveryStatusComponent)
      },
      {
        path: 'pickup',
        loadComponent: () => import('./features/officer/pickup/pickup-scheduling.component').then(m => m.PickupSchedulingComponent)
      },
      {
        path: 'history',
        loadComponent: () => import('./features/officer/history/officer-history.component').then(m => m.OfficerHistoryComponent)
      },
      {
        path: 'invoice/:bookingId',
        loadComponent: () => import('./features/invoice/invoice.component').then(m => m.InvoiceComponent)
      },
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      }
    ]
  },

  // Catch-all route
  {
    path: '**',
    redirectTo: '/login'
  }
];
