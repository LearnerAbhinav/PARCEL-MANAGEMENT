import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '../constants/enums';
import { AuthService } from '../services/auth.service';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isAuthenticated()) {
    router.navigate(['/login']);
    return false;
  }

  // Read expected role from route data (configured in app.routes.ts)
  const expectedRole: Role = route.data['role'];
  const currentRole = authService.getRole();

  if (currentRole === expectedRole) {
    return true;
  }

  // Role mismatch: redirect to their own role dashboard
  if (currentRole === Role.CUSTOMER) {
    router.navigate(['/customer/dashboard']);
  } else if (currentRole === Role.OFFICER) {
    router.navigate(['/officer/dashboard']);
  } else {
    router.navigate(['/login']);
  }
  return false;
};
