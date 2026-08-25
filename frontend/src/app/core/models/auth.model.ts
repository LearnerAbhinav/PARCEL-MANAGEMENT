import { Role } from '../constants/enums';

export interface User {
  userId: string;
  role: Role;
  active?: boolean;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: string;
  role: Role;
  expiresIn: number;
}

export interface CustomerPreferences {
  mailDeliveryNotification: boolean;
  smsNotification: boolean;
  emailNotification: boolean;
}

export interface RegisterRequest {
  customerName: string;
  email: string;
  countryCode: string;
  mobileNumber: string;
  address: string;
  zipCode: string;
  postalCode: string;
  userId: string;
  password: string;
  confirmPassword: string;
  preferences: CustomerPreferences;
}
