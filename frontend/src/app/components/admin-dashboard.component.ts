import { Component, OnInit } from '@angular/core';
import { UserService } from '../services/user.service';
import { ReservationService } from '../services/reservation.service';
import { CarService } from '../services/car.service';

@Component({
  selector: 'app-admin-dashboard',
  template: `
    <div class="dashboard-container">
      <h2>Admin Dashboard</h2>

      <!-- Utilisateurs -->
      <section class="card-section">
        <h3>Utilisateurs</h3>
        <div *ngIf="users.length===0" class="empty-msg">Aucun utilisateur</div>
        <table *ngIf="users.length>0" class="table">
          <thead>
            <tr>
              <th>ID</th><th>Nom</th><th>Email</th><th>Rôle</th><th>Enabled</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let u of users">
              <td>{{u.id}}</td>
              <td>{{u.prenom}} {{u.nom}}</td>
              <td>{{u.email}}</td>
              <td>{{u.role}}</td>
              <td>
                <span [class.enabled]="u.enabled" [class.disabled]="!u.enabled">
                  {{u.enabled?'ACTIF':'INACTIF'}}
                </span>
              </td>
              <td>
                <button (click)="toggleRole(u)" class="btn blue">Basculer rôle</button>
                <button (click)="toggleStatus(u)" class="btn orange">{{u.enabled?'Désactiver':'Activer'}}</button>
                <button (click)="deleteUser(u)" class="btn red">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>

      <!-- Ajouter Voiture -->
      <section class="card-section">
        <h3>Ajouter une voiture</h3>
        <form (submit)="addCar()" class="form">
          <input type="text" placeholder="Marque" [(ngModel)]="newCar.marque" name="marque" required>
          <input type="text" placeholder="Modèle" [(ngModel)]="newCar.modele" name="modele" required>
          <input type="text" placeholder="Type" [(ngModel)]="newCar.type" name="type" required>
          <input type="number" placeholder="Année" [(ngModel)]="newCar.annee" name="annee" required>
          <input type="number" placeholder="Prix par jour" [(ngModel)]="newCar.prixParJour" name="prixParJour" required>
          <input type="text" placeholder="Couleur" [(ngModel)]="newCar.couleur" name="couleur" required>
          <input type="text" placeholder="Plaque" [(ngModel)]="newCar.plaque" name="plaque" required>
          <select [(ngModel)]="newCar.statut" name="statut" required>
            <option *ngFor="let s of statusOptions" [value]="s">{{s}}</option>
          </select>
          <input type="file" (change)="onFileSelected($event)">
          <textarea placeholder="Description" [(ngModel)]="newCar.description" name="description"></textarea>
          <input type="text" placeholder="Options" [(ngModel)]="newCar.options" name="options">
          <button type="submit" class="btn green">Ajouter Voiture</button>
        </form>
      </section>

      <!-- Voitures -->
      <section class="card-section">
        <h3>Voitures</h3>
        <div *ngIf="cars.length===0" class="empty-msg">Aucune voiture</div>
        <table *ngIf="cars.length>0" class="table">
          <thead>
            <tr><th>ID</th><th>Marque</th><th>Modèle</th><th>Type</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let c of cars">
              <td>{{c.id}}</td>
              <td>{{c.marque}}</td>
              <td>{{c.modele}}</td>
              <td>{{c.type}}</td>
              <td>
                <span [class.enabled]="c.statut==='DISPONIBLE'" [class.disabled]="c.statut!=='DISPONIBLE'">
                  {{c.statut}}
                </span>
              </td>
              <td>
                <button (click)="toggleCarStatus(c)" class="btn orange">Basculer statut</button>
                <button (click)="deleteCar(c)" class="btn red">Supprimer</button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>

      <!-- Réservations -->
      <section class="card-section">
        <h3>Réservations en attente</h3>
        <div *ngIf="reservations.length===0" class="empty-msg">Aucune réservation en attente</div>
        <ul class="reservation-list">
          <li *ngFor="let r of reservations">
            <div>Réservation #{{r.id}} - Voiture: {{r.car?.marque}} {{r.car?.modele}} - Par: {{r.user?.prenom}} {{r.user?.nom}} - Du: {{r.dateDebut | date:'dd/MM/yyyy'}} au {{r.dateFin | date:'dd/MM/yyyy'}}</div>
            <div>
              <button (click)="updateReservation(r,'CONFIRMEE')" class="btn green">Confirmer</button>
              <button (click)="updateReservation(r,'ANNULEE')" class="btn red">Refuser</button>
            </div>
          </li>
        </ul>
      </section>
    </div>
  `,
  styles: [`
    .dashboard-container { padding: 20px; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color:#f7f9fc; min-height:100vh; }
    h2 { text-align: center; color:#1e3a8a; margin-bottom:30px; font-size:2rem; }
    .card-section { background:#fff; padding:20px; border-radius:12px; box-shadow:0 8px 20px rgba(0,0,0,0.1); margin-bottom:30px; }
    h3 { color:#1e3a8a; margin-bottom:15px; }
    .table { width:100%; border-collapse:collapse; margin-top:10px; }
    .table th, .table td { padding:12px 15px; text-align:left; }
    .table thead { background:#1e3a8a; color:white; }
    .table tbody tr { background:#f3f6f9; border-bottom:1px solid #ddd; }
    .btn { border:none; padding:6px 12px; border-radius:8px; font-weight:bold; cursor:pointer; margin:0 2px; }
    .btn.blue { background:#3b82f6; color:white; }
    .btn.orange { background:#f59e0b; color:white; }
    .btn.red { background:#ef4444; color:white; }
    .btn.green { background:#10b981; color:white; }
    .enabled { background:#22c55e; color:white; padding:5px 10px; border-radius:8px; font-weight:bold; }
    .disabled { background:#ef4444; color:white; padding:5px 10px; border-radius:8px; font-weight:bold; }
    .empty-msg { color:#888; font-style:italic; margin:10px 0; }
    .form { display:flex; flex-direction:column; gap:12px; max-width:600px; }
    .form input, .form select, .form textarea { padding:8px; border-radius:8px; border:1px solid #ccc; }
    .reservation-list { list-style:none; padding:0; }
    .reservation-list li { background:#f3f6f9; margin-bottom:10px; padding:12px 15px; border-radius:10px; display:flex; justify-content:space-between; align-items:center; }
    .reservation-list li div button { margin-left:5px; }
    img { width:80px; border-radius:8px; }
  `]
})
export class AdminDashboardComponent implements OnInit {
  users: any[] = [];
  reservations: any[] = [];
  cars: any[] = [];

  newCar: any = { statut: 'DISPONIBLE' };
  selectedFile: File | null = null;
  statusOptions: string[] = ['DISPONIBLE', 'EN_MAINTENANCE', 'HORS_SERVICE'];

  constructor(
    private userService: UserService,
    private reservationService: ReservationService,
    private carService: CarService
  ) {}

  ngOnInit() {
    this.loadUsers();
    this.loadReservations();
    this.loadCars();
  }

  loadUsers() { this.userService.getAllUsers().subscribe((res:any) => this.users = res?.data || res || []); }
  toggleRole(u:any) { const newRole = u.role==='ADMIN'?'USER':'ADMIN'; this.userService.updateUserRole(u.id,newRole).subscribe(()=>this.loadUsers()); }
  toggleStatus(u:any) { this.userService.updateUserStatus(u.id,!u.enabled).subscribe(()=>this.loadUsers()); }
  deleteUser(u:any) { if(confirm('Supprimer cet utilisateur ?')) this.userService.deleteUser(u.id).subscribe(()=>this.loadUsers()); }

  loadReservations() { this.reservationService.getByStatus('EN_ATTENTE').subscribe((res:any) => this.reservations = res?.data || res || []); }
  updateReservation(r:any, status:string) { this.reservationService.updateStatus(r.id,status).subscribe(()=>this.loadReservations()); }

  loadCars() { this.carService.getAll().subscribe((res:any)=>this.cars = res?.data || res || []); }
  deleteCar(c:any) { if(confirm('Supprimer cette voiture ?')) this.carService.deleteCar(c.id).subscribe(()=>this.loadCars()); }
  toggleCarStatus(c:any) { const newStatus = c.statut==='DISPONIBLE'?'EN_MAINTENANCE':'DISPONIBLE'; this.carService.updateCarStatus(c.id,newStatus).subscribe(()=>this.loadCars()); }

  onFileSelected(event:any) { this.selectedFile = event.target.files[0] ?? null; }

  addCar() {
  // Validation simple
  if(!this.newCar.marque || !this.newCar.modele || !this.newCar.type || 
     !this.newCar.annee || !this.newCar.prixParJour || 
     !this.newCar.couleur || !this.newCar.plaque){
    alert('Veuillez remplir tous les champs');
    return;
  }

  const formData = new FormData();
  // On ajoute chaque champ séparément, comme attendu par Spring Boot
  formData.append('marque', this.newCar.marque);
  formData.append('modele', this.newCar.modele);
  formData.append('type', this.newCar.type);
  formData.append('annee', this.newCar.annee.toString());
  formData.append('prixParJour', this.newCar.prixParJour.toString());
  formData.append('couleur', this.newCar.couleur);
  formData.append('plaque', this.newCar.plaque);
  formData.append('statut', this.newCar.statut || 'DISPONIBLE');
  if(this.newCar.description) formData.append('description', this.newCar.description);
  if(this.newCar.options) formData.append('options', this.newCar.options);
  if(this.selectedFile) formData.append('imageUrl', this.selectedFile, this.selectedFile.name);

  this.carService.createCar(formData).subscribe(() => {
    alert('Voiture ajoutée avec succès');
    this.newCar = { statut: 'DISPONIBLE' }; // reset form
    this.selectedFile = null;
    this.loadCars();
  }, err => {
    console.error(err);
    alert('Erreur lors de l\'ajout de la voiture');
  });
}

}
