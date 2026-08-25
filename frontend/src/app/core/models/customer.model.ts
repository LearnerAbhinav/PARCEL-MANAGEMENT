import { CustomerPreferences } from './auth.model';

export interface CustomerProfile {
  userId: string;
  customerName: string;
  email: string;
  countryCode: string;
  mobileNumber: string;
  address: string;
  zipCode: string;
  postalCode: string;
  preferences?: CustomerPreferences;
}

export interface SupportContact {
  contactNumber: string;
  mailId: string;
  address: string;
}
