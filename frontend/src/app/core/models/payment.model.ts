import { PaymentMode } from '../constants/enums';

export interface PaymentRequest {
  bookingId: string;
  amount: number;
  paymentMode: PaymentMode;
  cardNumber: string;
  cardHolderName: string;
  expiryDate: string;
  cvv: string;
  idempotencyKey: string;
}

export interface PaymentResponse {
  paymentId: string;
  bookingId: string;
  amount: number;
  paymentMode: PaymentMode;
  cardLastFourDigits: string;
  cardHolderName: string;
  status: string;
  paymentTimestamp: string;
  createdAt: string;
}
