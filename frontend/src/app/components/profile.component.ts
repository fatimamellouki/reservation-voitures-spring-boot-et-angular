import { Component, OnInit } from '@angular/core';
import { UserService } from '../services/user.service';

@Component({
  selector: 'app-profile',
  template: `
    <div style="display:flex; justify-content:center; align-items:center; min-height:80vh; background:#f0f4f8; font-family:Arial, sans-serif;">
      <div style="background:#fff; padding:30px; border-radius:15px; box-shadow:0 10px 25px rgba(0,0,0,0.1); width:350px; text-align:center;">
        <h2 style="color:#1e3a8a; margin-bottom:20px; font-size:24px;">Profil Utilisateur</h2>
        
        <div *ngIf="user">
          <p style="font-size:18px; font-weight:bold; color:#333; margin:5px 0;">
            {{user.firstName}} {{user.lastName}}
          </p>
          <p style="font-size:16px; color:#555; margin:5px 0;">
            {{user.email}}
          </p>
        </div>

        <div *ngIf="!user" style="color:#888; font-style:italic;">Chargement du profil...</div>
      </div>
    </div>
  `
})
export class ProfileComponent implements OnInit {
  user: any;

  constructor(private userService: UserService) {}

  ngOnInit() {
    this.userService.getProfile().subscribe((res: any) => {
      this.user = res?.data || res;
    });
  }
}
