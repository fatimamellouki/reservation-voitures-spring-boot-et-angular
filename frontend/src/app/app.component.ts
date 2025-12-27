import { Component } from '@angular/core';
import { TokenService } from './core/token.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-root',
  template: `
    <nav style="display:flex; align-items:center; justify-content:space-between; padding:10px 20px; background-color:#1e3a8a; color:white; box-shadow:0 4px 10px rgba(0,0,0,0.1); border-radius:0 0 12px 12px;">
      <div style="font-weight:bold; font-size:1.5rem; cursor:pointer;" routerLink="/">CarRental</div>
      <div style="display:flex; align-items:center; gap:15px; font-weight:500;">
        <a routerLink="/" style="color:white; text-decoration:none; transition: color 0.3s;">Accueil</a>

        <ng-container *ngIf="!tokenService.getToken()">
          <a routerLink="/login" style="color:white; text-decoration:none; transition: color 0.3s;">Connexion</a>
          <a routerLink="/register" style="color:white; text-decoration:none; transition: color 0.3s;">Inscription</a>
        </ng-container>

        <ng-container *ngIf="tokenService.getToken()">
          <a routerLink="/profile" style="color:white; text-decoration:none; transition: color 0.3s;">Profil</a>
          <a routerLink="/my-reservations" style="color:white; text-decoration:none; transition: color 0.3s;">Mes réservations</a>
          <a (click)="logout()" style="color:white; text-decoration:none; cursor:pointer; transition: color 0.3s;">Déconnexion</a>
        </ng-container>

        <ng-container *ngIf="tokenService.isAdmin()">
          <a routerLink="/admin" style="color:white; text-decoration:none; font-weight:bold; transition: color 0.3s;">Admin</a>
        </ng-container>
      </div>
    </nav>

    <div class="container" style="max-width:1200px; margin:20px auto; padding:0 15px;">
      <router-outlet></router-outlet>
    </div>
  `
})
export class AppComponent {
  constructor(public tokenService: TokenService, private router: Router) {}

  logout() {
    this.tokenService.removeToken();
    this.router.navigate(['/login']);
  }
}
