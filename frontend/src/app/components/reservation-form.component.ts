import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../services/reservation.service';
import { ActivatedRoute, Router } from '@angular/router';
import { TokenService } from '../core/token.service';

@Component({
  selector: 'app-reservation-form',
  template: `
    <div class="reservation-container">
      <div class="reservation-card">
        <h2>🚗 Nouvelle réservation</h2>

        <form (ngSubmit)="create()" #f="ngForm">

          <div class="form-group">
            <label>ID Voiture</label>
            <input
              type="text"
              [(ngModel)]="payload.carId"
              name="carId"
              readonly
            />
          </div>

          <div class="form-group">
            <label>Date de début</label>
            <input
              type="date"
              [(ngModel)]="payload.startDate"
              name="startDate"
              required
              [min]="minDate"
            />
          </div>

          <div class="form-group">
            <label>Date de fin</label>
            <input
              type="date"
              [(ngModel)]="payload.endDate"
              name="endDate"
              required
              [min]="payload.startDate || minDate"
            />
          </div>

          <div class="form-group">
            <label>Notes (optionnel)</label>
            <textarea
              rows="3"
              [(ngModel)]="payload.notes"
              name="notes"
              placeholder="Ex: Besoin d’un siège bébé..."
            ></textarea>
          </div>

          <button type="submit" [disabled]="f.invalid">
            Confirmer la réservation
          </button>

        </form>
      </div>
    </div>
  `,
  styles: [`
    .reservation-container {
      min-height: 80vh;
      display: flex;
      justify-content: center;
      align-items: center;
      background: linear-gradient(135deg, #e0e7ff, #f8fafc);
      padding: 20px;
    }

    .reservation-card {
      background: white;
      padding: 30px 35px;
      border-radius: 16px;
      width: 100%;
      max-width: 420px;
      box-shadow: 0 15px 40px rgba(0,0,0,0.12);
      animation: fadeIn 0.6s ease;
    }

    h2 {
      text-align: center;
      margin-bottom: 25px;
      color: #1e3a8a;
    }

    .form-group {
      display: flex;
      flex-direction: column;
      margin-bottom: 15px;
    }

    label {
      font-weight: 600;
      margin-bottom: 6px;
      color: #374151;
    }

    input, textarea {
      padding: 10px 12px;
      border-radius: 10px;
      border: 1px solid #d1d5db;
      font-size: 14px;
      transition: all 0.3s ease;
    }

    input:focus, textarea:focus {
      outline: none;
      border-color: #2563eb;
      box-shadow: 0 0 0 3px rgba(37,99,235,0.15);
    }

    textarea {
      resize: none;
    }

    button {
      margin-top: 10px;
      width: 100%;
      padding: 12px;
      border: none;
      border-radius: 12px;
      background: linear-gradient(135deg, #2563eb, #1e40af);
      color: white;
      font-size: 15px;
      font-weight: bold;
      cursor: pointer;
      transition: transform 0.2s ease, box-shadow 0.2s ease;
    }

    button:hover:not(:disabled) {
      transform: translateY(-1px);
      box-shadow: 0 10px 20px rgba(37,99,235,0.4);
    }

    button:disabled {
      background: #9ca3af;
      cursor: not-allowed;
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
        transform: translateY(15px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
  `]
})
export class ReservationFormComponent implements OnInit {

  payload: any = {};
  minDate: string = new Date().toISOString().split('T')[0]; // Aujourd'hui

  constructor(
    private reservationService: ReservationService,
    private route: ActivatedRoute,
    private router: Router,
    private tokenService: TokenService
  ) {}

  ngOnInit() {
    const carId = this.route.snapshot.queryParamMap.get('carId');
    if (carId) {
      this.payload.carId = Number(carId);
    }
  }

  create() {
    if (!this.tokenService.getToken()) {
      alert('Veuillez vous connecter pour réserver');
      this.router.navigate(['/login']);
      return;
    }

    if (!this.payload.carId || !this.payload.startDate || !this.payload.endDate) {
      alert('Veuillez remplir tous les champs obligatoires');
      return;
    }

    // Vérification logique : la date de fin >= date de début
    if (new Date(this.payload.endDate) < new Date(this.payload.startDate)) {
      alert('La date de fin doit être après la date de début');
      return;
    }

    const body = {
      carId: Number(this.payload.carId),
      dateDebut: this.payload.startDate,
      dateFin: this.payload.endDate,
      notes: this.payload.notes || null
    };

    this.reservationService.create(body).subscribe({
      next: () => {
        alert('✅ Réservation créée avec succès');
        this.router.navigate(['/my-reservations']);
      },
      error: (err) => {
        console.error('Reservation error', err);
        alert(err?.error?.message || 'Erreur lors de la création de la réservation');
      }
    });
  }
}
