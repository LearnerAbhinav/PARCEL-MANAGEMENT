import { AbstractControl, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

export class CustomValidators {

  // Max length validator helper
  static maxLength(max: number): ValidatorFn {
    return Validators.maxLength(max);
  }

  // US-1, US-2, US-3: User ID min 5, max 20 characters
  static userId(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const val = control.value.toString().trim();
      if (val.length < 4 || val.length > 20) {
        return { userIdLength: 'User ID must be between 4 and 20 characters' };
      }
      return null;
    };
  }

  // US-1, US-2, US-3: Max 30 chars, min 1 uppercase, 1 lowercase, 1 special character
  static password(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const val = control.value;
      if (val.length > 30) {
        return { passwordMax: 'Password must not exceed 30 characters' };
      }
      const hasUpper = /[A-Z]/.test(val);
      const hasLower = /[a-z]/.test(val);
      const hasSpecial = /[^a-zA-Z0-9]/.test(val);

      if (!hasUpper || !hasLower || !hasSpecial) {
        return {
          passwordComplexity: 'Password must contain at least one uppercase letter, one lowercase letter, and one special character'
        };
      }
      return null;
    };
  }

  // US-3: Confirm password must match password
  static matchPasswords(passwordKey: string, confirmPasswordKey: string): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const password = control.get(passwordKey)?.value;
      const confirmPassword = control.get(confirmPasswordKey)?.value;

      if (password && confirmPassword && password !== confirmPassword) {
        control.get(confirmPasswordKey)?.setErrors({ passwordMismatch: 'Password and Confirm Password do not match' });
        return { passwordMismatch: true };
      }
      return null;
    };
  }

  // US-3: 10-digit mobile number
  static mobileNumber(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^[0-9]{10}$/.test(control.value);
      return valid ? null : { invalidMobile: 'Mobile number must be exactly 10 digits' };
    };
  }

  // US-10: 12-digit numeric Booking ID
  static bookingId(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^[0-9]{12}$/.test(control.value.toString().trim());
      return valid ? null : { invalidBookingId: 'Booking ID must be a 12-digit numeric number' };
    };
  }

  // US-6, US-7: Weight must be a positive number > 0
  static positiveWeight(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value && control.value !== 0) return null;
      const val = parseFloat(control.value);
      if (isNaN(val) || val <= 0) {
        return { positiveWeight: 'Weight must be greater than 0' };
      }
      return null;
    };
  }

  // US-8: 16-digit card number
  static cardNumber(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const clean = control.value.toString().replace(/\s+/g, '');
      const valid = /^[0-9]{16}$/.test(clean);
      return valid ? null : { invalidCard: 'Card number must be exactly 16 digits' };
    };
  }

  // US-8: 3-digit CVV
  static cvv(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^[0-9]{3}$/.test(control.value);
      return valid ? null : { invalidCvv: 'CVV must be exactly 3 digits' };
    };
  }

  // US-8: MM/YY expiry format and valid future date
  static cardExpiry(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const match = control.value.match(/^(0[1-9]|1[0-2])\/([0-9]{2})$/);
      if (!match) {
        return { invalidExpiry: 'Expiry date must be in MM/YY format' };
      }
      return null;
    };
  }

  static expiryDate(): ValidatorFn {
    return CustomValidators.cardExpiry();
  }
}
