import { Injectable } from '@angular/core';
import { Role } from '../constants/enums';
import { User } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class StorageService {

  private readonly TOKEN_KEY = 'pms_auth_token';
  private readonly USER_KEY = 'pms_user';

  saveToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
  }

  getToken(): string | null {
    const token = localStorage.getItem(this.TOKEN_KEY);
    if (!token) return null;

    // Check if token is expired
    if (this.isTokenExpired(token)) {
      this.clear();
      return null;
    }

    return token;
  }

  saveUser(user: User): void {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }

  getUser(): User | null {
    const userStr = localStorage.getItem(this.USER_KEY);
    if (!userStr) return null;
    try {
      return JSON.parse(userStr);
    } catch {
      return null;
    }
  }

  getRole(): Role | null {
    const user = this.getUser();
    return user ? user.role : null;
  }

  getUserId(): string | null {
    const user = this.getUser();
    return user ? user.userId : null;
  }

  clear(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
  }

  hasToken(): boolean {
    return !!this.getToken(); // getToken() now checks expiry
  }

  /**
   * Decode JWT payload and check exp claim.
   * Returns true if the token is expired or unparseable.
   */
  private isTokenExpired(token: string): boolean {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return true;

      // Base64url decode the payload (second part)
      const payload = parts[1];
      const decoded = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
      const parsed = JSON.parse(decoded);

      if (!parsed.exp) return false; // No exp claim — assume valid

      // exp is in seconds, Date.now() is in milliseconds
      const expiryMs = parsed.exp * 1000;
      return Date.now() >= expiryMs;
    } catch {
      // If we can't parse the token, treat it as expired for safety
      return true;
    }
  }
}
