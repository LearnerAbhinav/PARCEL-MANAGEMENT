import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../constants/api-endpoints';
import { ApiResponse } from '../models/api-response.model';
import {
  BookingHistoryRow,
  BookingRequest,
  BookingResponse,
  InvoiceResponse,
  PagedResponse,
  PickupScheduleRequest,
  PickupScheduleResponse,
  PriceBreakdown,
  PriceCalculationRequest
} from '../models/booking.model';

@Injectable({
  providedIn: 'root'
})
export class BookingService {

  constructor(private http: HttpClient) {}

  createBooking(request: BookingRequest): Observable<ApiResponse<BookingResponse>> {
    return this.http.post<ApiResponse<BookingResponse>>(API_ENDPOINTS.booking.create, request);
  }

  getBooking(bookingId: string): Observable<ApiResponse<BookingResponse>> {
    return this.http.get<ApiResponse<BookingResponse>>(API_ENDPOINTS.booking.getById(bookingId));
  }

  calculatePrice(request: PriceCalculationRequest): Observable<ApiResponse<PriceBreakdown>> {
    return this.http.post<ApiResponse<PriceBreakdown>>(API_ENDPOINTS.booking.calculatePrice, request);
  }

  getInvoice(bookingId: string): Observable<ApiResponse<InvoiceResponse>> {
    return this.http.get<ApiResponse<InvoiceResponse>>(API_ENDPOINTS.booking.invoice(bookingId));
  }

  getCustomerHistory(page: number = 0, size: number = 10): Observable<ApiResponse<PagedResponse<BookingHistoryRow>>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<ApiResponse<PagedResponse<BookingHistoryRow>>>(API_ENDPOINTS.booking.customerHistory, { params });
  }

  getOfficerHistory(customerId: string, startDate: string, endDate: string, page: number = 0, size: number = 10): Observable<ApiResponse<PagedResponse<BookingHistoryRow>>> {
    const params = new HttpParams()
      .set('customerId', customerId)
      .set('startDate', startDate)
      .set('endDate', endDate)
      .set('page', page)
      .set('size', size);
    return this.http.get<ApiResponse<PagedResponse<BookingHistoryRow>>>(API_ENDPOINTS.booking.officerHistory, { params });
  }

  schedulePickup(request: PickupScheduleRequest): Observable<ApiResponse<PickupScheduleResponse>> {
    return this.http.post<ApiResponse<PickupScheduleResponse>>(API_ENDPOINTS.booking.pickupSchedule, request);
  }

  getPickupSchedule(bookingId: string): Observable<ApiResponse<PickupScheduleResponse>> {
    return this.http.get<ApiResponse<PickupScheduleResponse>>(API_ENDPOINTS.booking.getPickup(bookingId));
  }
}
