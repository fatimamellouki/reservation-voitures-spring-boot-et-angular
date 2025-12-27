import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  constructor(private http: HttpClient) {}

  process(payload: any) { return this.http.post(`${environment.apiUrl}/payments`, payload); }
  getByReservation(reservationId: number) { return this.http.get(`${environment.apiUrl}/payments/reservation/${reservationId}`); }
}