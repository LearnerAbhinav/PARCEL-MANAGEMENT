import { Component, OnInit, OnDestroy, isDevMode } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { CustomValidators } from '../../../core/validators/custom-validators';
import { Role } from '../../../core/constants/enums';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  loginForm!: FormGroup;
  isLoading = false;
  errorMessage = '';
  sessionExpired = false;

  // Only show demo buttons in development mode
  isDevMode = isDevMode();

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    // If already authenticated, redirect to appropriate dashboard
    if (this.authService.isAuthenticated()) {
      this.redirectByRole(this.authService.getRole());
    }

    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['sessionExpired']) {
        this.sessionExpired = true;
      }
    });

    this.initForm();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  initForm(): void {
    this.loginForm = this.fb.group({
      userId: ['', [Validators.required, CustomValidators.userId()]],
      password: ['', [Validators.required, CustomValidators.password()]]
    });
  }

  // Quick fill for testing — only available in development mode
  fillDemoCustomer(): void {
    if (!this.isDevMode) return;
    this.loginForm.patchValue({
      userId: 'customer1',
      password: 'Password@123'
    });
    this.errorMessage = '';
  }

  fillDemoOfficer(): void {
    if (!this.isDevMode) return;
    this.loginForm.patchValue({
      userId: 'officer1',
      password: 'Password@123'
    });
    this.errorMessage = '';
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.sessionExpired = false;

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    const { userId, password } = this.loginForm.value;

    this.authService.login({ userId, password }).pipe(takeUntil(this.destroy$)).subscribe({
      next: (response) => {
        this.isLoading = false;
        if (response.success && response.data) {
          this.redirectByRole(response.data.role);
        }
      },
      error: (err) => {
        this.isLoading = false;
        if (err.error && err.error.message) {
          this.errorMessage = err.error.message;
        } else {
          this.errorMessage = 'Invalid User ID or Password. Please try again.';
        }
      }
    });
  }

  private redirectByRole(role: Role | null): void {
    if (role === Role.OFFICER) {
      this.router.navigate(['/officer/dashboard']);
    } else {
      this.router.navigate(['/customer/dashboard']);
    }
  }

  // Helper getters for form validation
  get f() {
    return this.loginForm.controls;
  }
}
