export enum Role {
  CUSTOMER = 'CUSTOMER',
  OFFICER = 'OFFICER'
}

export enum ParcelSize {
  SMALL = 'SMALL',
  MEDIUM = 'MEDIUM',
  LARGE = 'LARGE',
  EXTRA_LARGE = 'EXTRA_LARGE'
}

export enum DeliverySpeed {
  STANDARD = 'STANDARD',
  EXPRESS = 'EXPRESS'
}

export enum PackagingPreference {
  STANDARD = 'STANDARD',
  CUSTOM = 'CUSTOM',
  ECO_FRIENDLY = 'ECO_FRIENDLY',
  FRAGILE = 'FRAGILE'
}

export enum PaymentMode {
  DEBIT = 'DEBIT',
  CREDIT = 'CREDIT'
}

export enum TrackingStatus {
  BOOKED = 'BOOKED',
  PICKED_UP = 'PICKED_UP',
  IN_TRANSIT = 'IN_TRANSIT',
  DELIVERED = 'DELIVERED',
  RETURNED = 'RETURNED'
}

export enum BookingStatus {
  BOOKED = 'BOOKED',
  PICKED_UP = 'PICKED_UP',
  IN_TRANSIT = 'IN_TRANSIT',
  DELIVERED = 'DELIVERED',
  RETURNED = 'RETURNED',
  CANCELLED = 'CANCELLED'
}
