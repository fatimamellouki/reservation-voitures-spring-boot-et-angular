import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class TokenService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly USER_KEY = 'auth_user';

  setToken(token: string) { localStorage.setItem(this.TOKEN_KEY, token); }
  getToken(): string | null { return localStorage.getItem(this.TOKEN_KEY); }
  removeToken() { localStorage.removeItem(this.TOKEN_KEY); localStorage.removeItem(this.USER_KEY); }

  setUser(user: any) { localStorage.setItem(this.USER_KEY, JSON.stringify(user)); }
  getUser(): any | null {
    const s = localStorage.getItem(this.USER_KEY);
    return s ? JSON.parse(s) : null;
  }
  removeUser() { localStorage.removeItem(this.USER_KEY); }

  isAdmin(): boolean { return this.getUser()?.role === 'ADMIN'; }
  isUser(): boolean { return this.getUser()?.role === 'USER'; }
}