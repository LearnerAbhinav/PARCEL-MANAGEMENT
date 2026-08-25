import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { API_ENDPOINTS } from '../constants/api-endpoints';
import { Role } from '../constants/enums';
import { ApiResponse } from '../models/api-response.model';
import { AuthResponse, RegisterRequest, User } from '../models/auth.model';
import { StorageService } from './storage.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private storageService: StorageService,
    private router: Router
  ) {
    const user = this.storageService.getUser();
    if (user && this.storageService.hasToken()) {
      this.currentUserSubject.next(user);
    }
  }

  login(credentials: { userId: string; password: string }): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(API_ENDPOINTS.auth.login, credentials).pipe(
      tap(response => {
        if (response.success && response.data) {
          const authData = response.data;
          this.storageService.saveToken(authData.token);
          const user: User = {
            userId: authData.userId,
            role: authData.role
          };
          this.storageService.saveUser(user);
          this.currentUserSubject.next(user);
        }
      })
    );
  }

  register(request: RegisterRequest): Observable<ApiResponse<string>> {
    return this.http.post<ApiResponse<string>>(API_ENDPOINTS.auth.register, request);
  }

  logout(): void {
    this.storageService.clear();
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  isAuthenticated(): boolean {
    return this.storageService.hasToken() && !!this.currentUserSubject.value;
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  getRole(): Role | null {
    const user = this.currentUserSubject.value;
    return user ? user.role : null;
  }

  isCustomer(): boolean {
    return this.getRole() === Role.CUSTOMER;
  }

  isOfficer(): boolean {
    return this.getRole() === Role.OFFICER;
  }
}
