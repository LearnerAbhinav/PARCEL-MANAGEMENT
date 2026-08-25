export const API_BASE_URL = 'http://localhost:8088';

export const API_ENDPOINTS = {
  auth: {
    login: `${API_BASE_URL}/api/auth/login`,
    register: `${API_BASE_URL}/api/auth/register`,
    me: `${API_BASE_URL}/api/auth/me`
  },
  customer: {
    me: `${API_BASE_URL}/api/customers/me`,
    getByUserId: (userId: string) => `${API_BASE_URL}/api/customers/${userId}`,
    create: `${API_BASE_URL}/api/customers`
  },
  support: {
    contact: `${API_BASE_URL}/api/support/contact`
  },
  booking: {
    create: `${API_BASE_URL}/api/bookings`,
    getById: (bookingId: string) => `${API_BASE_URL}/api/bookings/${bookingId}`,
    calculatePrice: `${API_BASE_URL}/api/bookings/calculate-price`,
    invoice: (bookingId: string) => `${API_BASE_URL}/api/bookings/${bookingId}/invoice`,
    customerHistory: `${API_BASE_URL}/api/bookings/customer/history`,
    officerHistory: `${API_BASE_URL}/api/bookings/officer/history`,
    pickupSchedule: `${API_BASE_URL}/api/pickups`,
    getPickup: (bookingId: string) => `${API_BASE_URL}/api/pickups/${bookingId}`
  },
  payment: {
    process: `${API_BASE_URL}/api/payments`,
    getByBookingId: (bookingId: string) => `${API_BASE_URL}/api/payments/booking/${bookingId}`
  },
  tracking: {
    getByBookingId: (bookingId: string) => `${API_BASE_URL}/api/tracking/${bookingId}`,
    shipped: `${API_BASE_URL}/api/tracking/shipped`,
    search: `${API_BASE_URL}/api/tracking/search`,
    updateStatus: (bookingId: string) => `${API_BASE_URL}/api/tracking/${bookingId}/status`,
    history: (bookingId: string) => `${API_BASE_URL}/api/tracking/${bookingId}/history`
  }
};
