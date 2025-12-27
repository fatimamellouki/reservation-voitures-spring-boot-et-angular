import { Component, OnInit } from '@angular/core';
import { CarService } from '../services/car.service';
import { Router } from '@angular/router';
import { TokenService } from '../core/token.service';

@Component({
  selector: 'app-car-list',
  template: `
    <div style="font-family:Arial, sans-serif; background:#f7f9fc; min-height:100vh;">

      <!-- ======= CAROUSEL D'ACCUEIL ======= -->
      <div style="position:relative; width:100%; height:400px; overflow:hidden; margin-bottom:40px; border-radius:12px;">
        <img [src]="carouselImages[currentSlide]" alt="Accueil" 
             style="width:100%; height:100%; object-fit:cover; transition:opacity 1s;" />
        <div style="position:absolute; bottom:20px; left:50%; transform:translateX(-50%);
                    display:flex; gap:10px;">
          <span *ngFor="let img of carouselImages; let i = index" 
                (click)="goToSlide(i)"
                [style.background]="currentSlide===i ? '#1e3a8a' : '#fff'"
                style="width:12px; height:12px; border-radius:50%; cursor:pointer; border:1px solid #1e3a8a;"></span>
        </div>
      </div>

      <!-- ======= TITRE ======= -->
      <h2 style="text-align:center; color:#1e3a8a; margin-bottom:30px;">Liste des voitures</h2>

      <!-- ======= LISTE DES VOITURES ======= -->
      <div *ngIf="cars.length === 0" style="color:#888; text-align:center;">Aucune voiture trouvée</div>
      <div *ngIf="cars.length>0" style="display:flex; flex-wrap:wrap; gap:20px; justify-content:center;">
        <div *ngFor="let c of cars" 
             style="background:#fff; padding:15px; border-radius:12px; 
                    box-shadow:0 6px 15px rgba(0,0,0,0.1); width:250px; 
                    text-align:center; transition: transform 0.3s; cursor:pointer;">
           <h3 style="color:#1e3a8a; margin:5px 0;">{{c.marque}} {{c.modele}}</h3>
          <p style="margin:5px 0;">Type: {{c.type}}</p>
          <p style="margin:5px 0;">Année: {{c.annee}}</p>
          <p style="margin:5px 0; font-weight:bold;" 
             [style.color]="c.statut === 'DISPONIBLE' ? '#22c55e' : '#ef4444'">
            {{c.statut}}
          </p>
          <button (click)="reserve(c)" 
                  style="padding:8px 14px; border:none; border-radius:8px; 
                         background:#3b82f6; color:white; font-weight:bold; cursor:pointer; 
                         transition: background 0.3s;"
                  onmouseenter="this.style.background='#2563eb'" 
                  onmouseleave="this.style.background='#3b82f6'">
            Réserver
          </button>
        </div>
      </div>

      <!-- ======= FOOTER ======= -->
      <footer style="margin-top:50px; background:#1e3a8a; color:white; padding:20px; text-align:center;">
        <p>&copy; 2025 CarRental. Tous droits réservés.</p>
      </footer>
    </div>
  `
})
export class CarListComponent implements OnInit {
  cars: any[] = [];
  carouselImages: string[] = [
    'assets/accueil1.jpg',
    'assets/accueil2.jpg',
    'assets/accueil3.jpg'
  ];
  currentSlide = 0;

  constructor(private carService: CarService, private router: Router, private tokenService: TokenService) {}

  ngOnInit() {
    this.carService.getAll().subscribe((res: any) => {
      this.cars = res?.data || res || [];
    });
    this.startCarousel();
  }

  reserve(car: any) {
    if (!this.tokenService.getToken()) {
      alert('Veuillez vous connecter pour réserver');
      this.router.navigate(['/login']);
      return;
    }
    this.router.navigate(['/reserve'], { queryParams: { carId: car.id } });
  }

  startCarousel() {
    setInterval(() => {
      this.currentSlide = (this.currentSlide + 1) % this.carouselImages.length;
    }, 4000);
  }

  goToSlide(index: number) {
    this.currentSlide = index;
  }
}
