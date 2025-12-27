import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ReservationService {
  constructor(private http: HttpClient) {}

  create(payload: any) { return this.http.post(`${environment.apiUrl}/reservations`, payload); }
  getMyReservations() { return this.http.get(`${environment.apiUrl}/reservations/my-reservations`); }
  getByUser(userId: number) { return this.http.get(`${environment.apiUrl}/reservations/user/${userId}`); }
  cancel(id: number) { return this.http.put(`${environment.apiUrl}/reservations/${id}/cancel`, {}); }
  checkAvailability(carId: number, params: any) { return this.http.get(`${environment.apiUrl}/reservations/check-availability/${carId}`, { params }); }

  // Admin methods
  getAll() { return this.http.get(`${environment.apiUrl}/reservations`); }
  getByCar(carId: number) { return this.http.get(`${environment.apiUrl}/reservations/car/${carId}`); }
  getByStatus(status: string) { return this.http.get(`${environment.apiUrl}/reservations/status/${status}`); }
  updateStatus(id: number, status: string) { return this.http.put(`${environment.apiUrl}/reservations/${id}/status?status=${status}`, {}); }
  deleteReservation(id: number) { return this.http.delete(`${environment.apiUrl}/reservations/${id}`); }
}