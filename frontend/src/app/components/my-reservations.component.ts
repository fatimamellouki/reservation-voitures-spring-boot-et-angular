import { Component, OnInit } from '@angular/core';
import { ReservationService } from '../services/reservation.service';

@Component({
  selector: 'app-my-reservations',
  template: `
    <div class="reservations-container">
      <h2>🗓 Mes réservations</h2>

      <div *ngIf="reservations.length === 0" class="no-reservations">
        Aucune réservation trouvée.
      </div>

      <div class="reservation-cards">
        <div class="reservation-card" *ngFor="let r of reservations">
          <h3>Réservation #{{ r.id }}</h3>
          <p><strong>Voiture :</strong> {{ r.car?.marque }} {{ r.car?.modele }}</p>
          <p><strong>Date début :</strong> {{ r.dateDebut | date:'dd/MM/yyyy' }}</p>
          <p><strong>Date fin :</strong> {{ r.dateFin | date:'dd/MM/yyyy' }}</p>
          <p><strong>Montant total :</strong> {{ r.montantTotal | currency:'EUR' }}</p>
          <p><strong>Statut :</strong> 
            <span [ngClass]="{
              'status-en-attente': r.statut === 'EN_ATTENTE',
              'status-confirmee': r.statut === 'CONFIRMEE',
              'status-annulee': r.statut === 'ANNULEE',
              'status-terminee': r.statut === 'TERMINEE'
            }">{{ r.statut }}</span>
          </p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .reservations-container {
      padding: 30px;
      max-width: 900px;
      margin: 0 auto;
      font-family: Arial, sans-serif;
    }

    h2 {
      text-align: center;
      margin-bottom: 25px;
      color: #1e3a8a;
    }

    .no-reservations {
      text-align: center;
      color: #6b7280;
      font-size: 16px;
    }

    .reservation-cards {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
      gap: 20px;
    }

    .reservation-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 10px 25px rgba(0,0,0,0.1);
      transition: transform 0.2s ease, box-shadow 0.2s ease;
    }

    .reservation-card:hover {
      transform: translateY(-3px);
      box-shadow: 0 15px 35px rgba(0,0,0,0.15);
    }

    h3 {
      margin-top: 0;
      color: #2563eb;
    }

    p {
      margin: 5px 0;
      color: #374151;
      font-size: 14px;
    }

    .status-en-attente {
      color: #f59e0b;
      font-weight: bold;
    }

    .status-confirmee {
      color: #10b981;
      font-weight: bold;
    }

    .status-annulee {
      color: #ef4444;
      font-weight: bold;
    }

    .status-terminee {
      color: #6366f1;
      font-weight: bold;
    }
  `]
})
export class MyReservationsComponent implements OnInit {
  reservations: any[] = [];

  constructor(private reservationService: ReservationService) {}

  ngOnInit() {
    this.reservationService.getMyReservations().subscribe({
      next: (res: any) => {
        this.reservations = res?.data || res || [];
      },
      error: (err) => {
        console.error('Erreur récupération réservations', err);
        this.reservations = [];
      }
    });
  }
}
