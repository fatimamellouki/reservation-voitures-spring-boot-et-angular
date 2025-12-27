import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AppComponent } from './app.component';
import { AppRoutingModule } from './app-routing.module';
import { TokenInterceptor } from './core/token.interceptor';
import { LoginComponent } from './components/login.component';
import { RegisterComponent } from './components/register.component';
import { CarListComponent } from './components/car-list.component';
import { CarDetailComponent } from './components/car-detail.component';
import { ReservationFormComponent } from './components/reservation-form.component';
import { MyReservationsComponent } from './components/my-reservations.component';
import { ProfileComponent } from './components/profile.component';
import { AdminDashboardComponent } from './components/admin-dashboard.component';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    RegisterComponent,
    CarListComponent,
    CarDetailComponent,
    ReservationFormComponent,
    MyReservationsComponent,
    ProfileComponent,
    AdminDashboardComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    AppRoutingModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: TokenInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }