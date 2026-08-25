import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../constants/api-endpoints';
import { ApiResponse } from '../models/api-response.model';
import { CustomerProfile, SupportContact } from '../models/customer.model';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {

  constructor(private http: HttpClient) {}

  getMyProfile(): Observable<ApiResponse<CustomerProfile>> {
    return this.http.get<ApiResponse<CustomerProfile>>(API_ENDPOINTS.customer.me);
  }

  getCustomerByUserId(userId: string): Observable<ApiResponse<CustomerProfile>> {
    return this.http.get<ApiResponse<CustomerProfile>>(API_ENDPOINTS.customer.getByUserId(userId));
  }

  getSupportContact(): Observable<ApiResponse<SupportContact>> {
    return this.http.get<ApiResponse<SupportContact>>(API_ENDPOINTS.support.contact);
  }
}
