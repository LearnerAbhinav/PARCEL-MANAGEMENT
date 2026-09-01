import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { CustomValidators } from '../../../core/validators/custom-validators';
import { RegisterRequest } from '../../../core/models/auth.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {

  registerForm!: FormGroup;
  isLoading = false;
  errorMessage = '';
  isRegistrationSuccess = false;
  registeredUserId = '';

  countryCodes = [
    { code: '+91', label: '+91 (India)' }
  ];

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initForm();
  }

  initForm(): void {
    this.registerForm = this.fb.group({
      // 1. Personal Information (US-3)
      customerName: ['', [Validators.required, Validators.maxLength(50), CustomValidators.alphabeticName()]],
      email: ['', [Validators.required, CustomValidators.email()]],
      countryCode: ['+91', [Validators.required]],
      mobileNumber: ['', [Validators.required, CustomValidators.mobileNumber()]],
      address: ['', [Validators.required, CustomValidators.validAddress()]],
      zipCode: ['', [Validators.required, CustomValidators.pinCode()]],
      postalCode: ['', [Validators.required, CustomValidators.pinCode()]],

      // 2. Username and Password (US-3)
      userId: ['', [Validators.required, CustomValidators.userId()]],
      password: ['', [Validators.required, CustomValidators.password()]],
      confirmPassword: ['', [Validators.required]],

      // 3. Preferences (US-3)
      preferences: this.fb.group({
        mailDeliveryNotification: [false],
        smsNotification: [false],
        emailNotification: [true]
      })
    }, {
      validators: [CustomValidators.matchPasswords('password', 'confirmPassword')]
    });
  }

  onReset(): void {
    this.registerForm.reset({
      countryCode: '+91',
      preferences: {
        mailDeliveryNotification: false,
        smsNotification: false,
        emailNotification: true
      }
    });
    this.errorMessage = '';
  }

  onSubmit(): void {
    this.errorMessage = '';

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    const formValue = this.registerForm.value;

    const request: RegisterRequest = {
      customerName: formValue.customerName,
      email: formValue.email,
      countryCode: formValue.countryCode,
      mobileNumber: formValue.mobileNumber,
      address: formValue.address,
      zipCode: formValue.zipCode,
      postalCode: formValue.postalCode,
      userId: formValue.userId,
      password: formValue.password,
      confirmPassword: formValue.confirmPassword,
      preferences: formValue.preferences
    };

    this.authService.register(request).subscribe({
      next: (response) => {
        this.isLoading = false;
        this.isRegistrationSuccess = true;
        this.registeredUserId = formValue.userId;
      },
      error: (err) => {
        this.isLoading = false;
        if (err.error && err.error.message) {
          this.errorMessage = err.error.message;
        } else {
          this.errorMessage = 'Registration failed. Please check your inputs and try again.';
        }
      }
    });
  }

  get f() {
    return this.registerForm.controls;
  }

  get pref() {
    return (this.registerForm.get('preferences') as FormGroup).controls;
  }

  onNumberInput(event: any, controlName: string): void {
    const input = event.target;
    const sanitized = input.value.replace(/[^0-9]/g, '');
    this.registerForm.get(controlName)?.setValue(sanitized, { emitEvent: false });
    input.value = sanitized;
  }
}
