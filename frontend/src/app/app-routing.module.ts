import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login.component';
import { RegisterComponent } from './components/register.component';
import { CarListComponent } from './components/car-list.component';
import { CarDetailComponent } from './components/car-detail.component';
import { ReservationFormComponent } from './components/reservation-form.component';
import { MyReservationsComponent } from './components/my-reservations.component';
import { ProfileComponent } from './components/profile.component';
import { AdminDashboardComponent } from './components/admin-dashboard.component';
import { AuthGuard } from './core/auth.guard';
import { AdminGuard } from './core/admin.guard';

const routes: Routes = [
  { path: '', component: CarListComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'cars/:id', component: CarDetailComponent },
  { path: 'reserve', component: ReservationFormComponent, canActivate: [AuthGuard] },
  { path: 'my-reservations', component: MyReservationsComponent, canActivate: [AuthGuard] },
  { path: 'profile', component: ProfileComponent, canActivate: [AuthGuard] },
  { path: 'admin', component: AdminDashboardComponent, canActivate: [AdminGuard] },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }