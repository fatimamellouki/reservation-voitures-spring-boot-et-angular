# Car Rental Frontend (Angular)

This folder contains a minimal Angular scaffold for the Car Rental backend.

Quick start:

1. Ensure the backend Spring Boot app is running (default: http://localhost:8080).
2. Install Angular CLI if not installed:
```
npm install -g @angular/cli
```
3. Install dependencies:
```
npm install
```
4. Start dev server (uses proxy to forward `/api` to backend):
```
npm start
```

Notes:
- Proxy config is in `proxy.conf.json` and forwards `/api` to `http://localhost:8080`.
- The scaffold includes basic services and components for: Auth (login/register), Cars (list & detail), Reservations (create & my-reservations), Payments (service), User profile, and an Admin dashboard.
- Token is stored in `localStorage` and sent in `Authorization: Bearer <token>` via an HTTP interceptor.

Node et installation des dépendances:
- **Node recommandé** : 18.x ou 20.x (Angular 17 ne supporte pas Node 24). Utilisez `nvm`/`nvm-windows` pour changer de version facilement.
- Pour installer les dépendances : `npm install` (si conflit de peer deps, `npm install --legacy-peer-deps` fonctionne comme solution temporaire).

Exemple (Windows + nvm-windows):
1. Installez nvm-windows (https://github.com/coreybutler/nvm-windows)
2. `nvm install 18.20.0`
3. `nvm use 18.20.0`
4. `npm install`
5. `npm start`

Files of interest:
- `src/app/core/*` : `AuthService`, `TokenService`, `TokenInterceptor`
- `src/app/services/*` : `CarService`, `ReservationService`, `PaymentService`, `UserService`
- `src/app/components/*` : small components for the main features

Next steps and suggestions:
- Add proper error handling and form validation
- Implement route guards and role-based UI for admin features
- Add styling (Angular Material or another UI lib)
- Add unit and e2e tests
