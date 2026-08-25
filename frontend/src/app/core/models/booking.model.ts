import { DeliverySpeed, PackagingPreference, ParcelSize, Role } from '../constants/enums';

export interface SenderInfo {
  name: string;
  address: string;
  contactDetails: string;
}

export interface ReceiverInfo {
  name: string;
  address: string;
  pinCode: string;
  contactDetails: string;
}

export interface BookingRequest {
  sender: SenderInfo;
  receiver: ReceiverInfo;
  parcelSize: ParcelSize;
  parcelWeight: number;
  contentsDescription?: string;
  deliverySpeed: DeliverySpeed;
  packagingPreference: PackagingPreference;
  pickupDate?: string;
  pickupTime?: string;
  dropoffDate?: string;
  dropoffTime?: string;
  insuranceOptedIn?: boolean;
  trackingOptedIn?: boolean;
  customerUserId?: string;
}

export interface PriceBreakdown {
  baseCost: number;
  sizeCost: number;
  weightCost: number;
  shippingCost: number;
  packagingCost: number;
  insuranceCost: number;
  trackingCost: number;
  totalCost: number;
}

export interface PriceCalculationRequest {
  parcelSize: ParcelSize;
  parcelWeight: number;
  deliverySpeed: DeliverySpeed;
  packagingPreference: PackagingPreference;
  insuranceOptedIn?: boolean;
  trackingOptedIn?: boolean;
}

export interface BookingResponse {
  bookingId: string;
  bookedByUserId: string;
  bookedByRole: Role;
  customerUserId?: string;
  status: string;
  bookingDate: string;
  senderName: string;
  senderAddress: string;
  senderContactDetails: string;
  receiverName: string;
  receiverAddress: string;
  receiverPinCode: string;
  receiverContactDetails: string;
  parcelSize: ParcelSize;
  parcelWeight: number;
  contentsDescription?: string;
  deliverySpeed: DeliverySpeed;
  packagingPreference: PackagingPreference;
  pickupDate?: string;
  pickupTime?: string;
  dropoffDate?: string;
  dropoffTime?: string;
  priceBreakdown: PriceBreakdown;
  insuranceOptedIn: boolean;
  trackingOptedIn: boolean;
  createdAt: string;
}

export interface InvoiceResponse {
  bookingId: string;
  receiverName: string;
  receiverAddress: string;
  receiverPin: string;
  receiverMobile: string;
  parcelWeight: number;
  parcelContentsDescription: string;
  parcelDeliveryType: string;
  parcelPackingPreference: string;
  parcelPickupTime?: string;
  parcelDropoffTime?: string;
  parcelServiceCost: number;
  parcelPaymentTime?: string;
}

export interface BookingHistoryRow {
  customerId: string;
  bookingId: string;
  bookingDate: string;
  receiverName: string;
  deliveredAddress: string;
  amount: number;
  status: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface PickupScheduleRequest {
  bookingId: string;
  scheduledDate: string;
  scheduledTime: string;
}

export interface PickupScheduleResponse {
  id: number;
  bookingId: string;
  scheduledDate: string;
  scheduledTime: string;
  scheduledByOfficerUserId: string;
  createdAt: string;
  updatedAt: string;
}
