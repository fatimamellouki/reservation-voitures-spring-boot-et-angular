import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { TokenService } from './token.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private http: HttpClient, private tokenService: TokenService) {}

  login(credentials: { email: string, password: string }) {
    return this.http.post(`${environment.apiUrl}/auth/login`, credentials);
  }

  register(payload: any) {
    return this.http.post(`${environment.apiUrl}/auth/register`, payload);
  }

  logout() { this.tokenService.removeToken(); }
}
