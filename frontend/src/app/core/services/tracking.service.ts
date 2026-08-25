import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../constants/api-endpoints';
import { ApiResponse } from '../models/api-response.model';
import { StatusUpdateRequest, TrackingResponse } from '../models/tracking.model';

@Injectable({
  providedIn: 'root'
})
export class TrackingService {

  constructor(private http: HttpClient) {}

  getTrackingStatus(bookingId: string): Observable<ApiResponse<TrackingResponse>> {
    return this.http.get<ApiResponse<TrackingResponse>>(API_ENDPOINTS.tracking.getByBookingId(bookingId));
  }

  getAllShippedPackages(): Observable<ApiResponse<TrackingResponse[]>> {
    return this.http.get<ApiResponse<TrackingResponse[]>>(API_ENDPOINTS.tracking.shipped);
  }

  searchPackages(bookingId?: string, customerId?: string): Observable<ApiResponse<TrackingResponse[]>> {
    let params = new HttpParams();
    if (bookingId && bookingId.trim()) {
      params = params.set('bookingId', bookingId.trim());
    }
    if (customerId && customerId.trim()) {
      params = params.set('customerId', customerId.trim());
    }
    return this.http.get<ApiResponse<TrackingResponse[]>>(API_ENDPOINTS.tracking.search, { params });
  }

  updateDeliveryStatus(bookingId: string, request: StatusUpdateRequest): Observable<ApiResponse<TrackingResponse>> {
    return this.http.post<ApiResponse<TrackingResponse>>(API_ENDPOINTS.tracking.updateStatus(bookingId), request);
  }
}
