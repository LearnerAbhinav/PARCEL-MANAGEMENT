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

  // Email validator with strict domain check
  static email(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(control.value.toString().trim());
      return valid ? null : { invalidEmail: 'Please enter a valid email address with a proper domain (e.g. user@domain.com)' };
    };
  }

  // US-1, US-2, US-3: Min 8 chars, max 30 chars, min 1 uppercase, 1 lowercase, 1 special character
  static password(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const val = control.value;
      if (val.length < 8) {
        return { passwordMin: 'Password must be at least 8 characters' };
      }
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

  // US-3: 10-digit mobile number, Indian pattern, no all zeros
  static mobileNumber(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^(?!([0-9])\1{9})[6-9][0-9]{9}$/.test(control.value);
      if (!valid) {
          return { invalidMobile: 'Enter a valid 10-digit Indian mobile number (e.g. starting with 6-9, not all same digits)' };
      }
      return null;
    };
  }

  // Name validator (letters and spaces only)
  static alphabeticName(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^[a-zA-Z\s]+$/.test(control.value);
      return valid ? null : { invalidName: 'Name must contain only letters and spaces' };
    };
  }

  // Address validator (must contain at least one letter)
  static validAddress(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /.*[a-zA-Z].*/.test(control.value);
      return valid ? null : { invalidAddress: 'Address must contain at least one letter' };
    };
  }

  // Pincode validator (6 digits, not starting with 0, not all same digits)
  static pinCode(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const valid = /^(?!([0-9])\1{5})[1-9][0-9]{5}$/.test(control.value.toString().trim());
      return valid ? null : { invalidPinCode: 'PIN code must be exactly 6 digits, start with 1-9, and not be repetitive' };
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
      const valid = /^(?!([0-9])\1{15})[0-9]{16}$/.test(clean);
      return valid ? null : { invalidCard: 'Card number must be exactly 16 digits and not fake' };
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

      // Validate the card is not expired
      const month = parseInt(match[1], 10);
      const year = 2000 + parseInt(match[2], 10);
      const now = new Date();
      const currentMonth = now.getMonth() + 1; // 0-indexed
      const currentYear = now.getFullYear();

      if (year < currentYear || (year === currentYear && month < currentMonth)) {
        return { expiredCard: 'Card has expired. Please use a valid card.' };
      }

      return null;
    };
  }

  static expiryDate(): ValidatorFn {
    return CustomValidators.cardExpiry();
  }

  /**
   * Validates that a date field is not set in the past.
   * Works with <input type="date"> values (YYYY-MM-DD format).
   */
  static futureDate(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const inputDate = new Date(control.value);
      const today = new Date();
      // Compare date-only (strip time)
      today.setHours(0, 0, 0, 0);
      inputDate.setHours(0, 0, 0, 0);

      if (inputDate < today) {
        return { pastDate: 'Date cannot be in the past' };
      }
      return null;
    };
  }

  /**
   * Validates that a date is not beyond a maximum number of days from today.
   * Useful for capping booking dates to a reasonable future range.
   */
  static maxFutureDate(maxDays: number = 365): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const inputDate = new Date(control.value);
      const maxDate = new Date();
      maxDate.setDate(maxDate.getDate() + maxDays);
      maxDate.setHours(23, 59, 59, 999);

      if (inputDate > maxDate) {
        return { tooFarFuture: `Date cannot be more than ${maxDays} days in the future` };
      }
      return null;
    };
  }

  /**
   * Validates that a date does not exceed today's date.
   * Useful for history filters where future dates don't make sense.
   */
  static maxToday(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const inputDate = new Date(control.value);
      const today = new Date();
      today.setHours(23, 59, 59, 999);

      if (inputDate > today) {
        return { futureDate: 'Date cannot be in the future' };
      }
      return null;
    };
  }
}
