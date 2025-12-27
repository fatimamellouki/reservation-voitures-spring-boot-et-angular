import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Car } from '../models/car';

@Injectable({ providedIn: 'root' })
export class CarService {

  private api = `${environment.apiUrl}/cars`;

  constructor(private http: HttpClient) {}

  getAll() {
    return this.http.get<Car[]>(this.api);
  }

  getAvailable() {
    return this.http.get<Car[]>(`${this.api}/available`);
  }

  getById(id: number) {
    return this.http.get<Car>(`${this.api}/${id}`);
  }

  search(params: any) {
    return this.http.get<Car[]>(`${this.api}/search`, { params });
  }

  deleteCar(id: number) {
    return this.http.delete(`${this.api}/${id}`);
  }

  updateCarStatus(id: number, status: string) {
    return this.http.patch(`${this.api}/${id}/status?status=${status}`, {});
  }

  // ✅ CORRIGÉ
  createCar(formData: FormData) {
    return this.http.post(this.api, formData);
  }
}
