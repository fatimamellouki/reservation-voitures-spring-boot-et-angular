import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CarService } from '../services/car.service';
import { TokenService } from '../core/token.service';

@Component({
  selector: 'app-car-detail',
  template: `
    <div *ngIf="car">
      <h2>{{car.marque}} {{car.modele}}</h2>
      <p>Type: {{car.type}}</p>
      <p>Prix par jour: {{car.prixParJour}} €</p>
      <button (click)="reserve()">Réserver</button>
    </div>
  `
})
export class CarDetailComponent implements OnInit {
  car: any;
  constructor(private route: ActivatedRoute, private router: Router, private carService: CarService, private tokenService: TokenService) {}
  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.carService.getById(id).subscribe((res: any) => this.car = res?.data || res);
  }

  reserve() {
    if (!this.tokenService.getToken()) { alert('Veuillez vous connecter pour réserver'); this.router.navigate(['/login']); return; }
    this.router.navigate(['/reserve'], { queryParams: { carId: this.car.id } });
  }
}