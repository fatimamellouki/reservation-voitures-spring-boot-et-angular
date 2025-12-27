import { Component } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { TokenService } from '../core/token.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  template: `
    <div style="font-family:Arial, sans-serif; background:#f7f9fc; min-height:100vh; display:flex; justify-content:center; align-items:center; padding:40px;">
      <div style="background:#fff; padding:30px 40px; border-radius:12px; box-shadow:0 6px 15px rgba(0,0,0,0.1); width:100%; max-width:400px;">
        <h2 style="text-align:center; color:#1e3a8a; margin-bottom:30px;">Connexion</h2>
        <form (submit)="login(); $event.preventDefault()">
          <div style="margin-bottom:20px;">
            <input placeholder="Email" [(ngModel)]="email" name="email" type="email" required 
                   style="width:100%; padding:12px; border-radius:8px; border:1px solid #ccc; outline:none;">
          </div>
          <div style="margin-bottom:20px;">
            <input placeholder="Mot de passe" type="password" [(ngModel)]="password" name="password" required
                   style="width:100%; padding:12px; border-radius:8px; border:1px solid #ccc; outline:none;">
          </div>
          <button type="submit" 
                  style="width:100%; padding:12px; border:none; border-radius:8px; background:#3b82f6; color:white; font-weight:bold; cursor:pointer; transition:0.3s;"
                  onmouseenter="this.style.background='#2563eb'" 
                  onmouseleave="this.style.background='#3b82f6'">
            Se connecter
          </button>
        </form>
      </div>
    </div>
  `
})
export class LoginComponent {
  email = '';
  password = '';

  constructor(private auth: AuthService, private tokenService: TokenService, private router: Router) {}

  login() {
    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: (res: any) => {
        const token = res?.data?.token;
        const user = res?.data?.user;
        if (token) this.tokenService.setToken(token);
        if (user) this.tokenService.setUser(user);
        alert('Connexion réussie');
        if (user?.role === 'ADMIN') this.router.navigate(['/admin']); 
        else this.router.navigate(['/']);
      },
      error: (err) => {
        console.error('Login error', err);
        alert(err?.error?.message || 'Erreur de connexion');
      }
    });
  }
}
