import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class UserService {
  constructor(private http: HttpClient) {}

  getProfile() { return this.http.get(`${environment.apiUrl}/users/profile`); }
  updateProfile(payload: any) { return this.http.put(`${environment.apiUrl}/users/profile`, payload); }
  changePassword(oldPass: string, newPass: string) { return this.http.put(`${environment.apiUrl}/users/profile/password?oldPassword=${oldPass}&newPassword=${newPass}`, {}); }

  // Admin methods
  getAllUsers() { return this.http.get(`${environment.apiUrl}/admin/users`); }
  getUserById(id: number) { return this.http.get(`${environment.apiUrl}/admin/users/${id}`); }
  updateUserRole(id: number, role: string) { return this.http.put(`${environment.apiUrl}/admin/users/${id}/role?role=${role}`, {}); }
  updateUserStatus(id: number, enabled: boolean) { return this.http.put(`${environment.apiUrl}/admin/users/${id}/status?enabled=${enabled}`, {}); }
  deleteUser(id: number) { return this.http.delete(`${environment.apiUrl}/admin/users/${id}`); }
}