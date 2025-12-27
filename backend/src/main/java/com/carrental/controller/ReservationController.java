package com.carrental.controller;

import com.carrental.dto.request.ReservationRequest;
import com.carrental.dto.response.ApiResponse;
import com.carrental.dto.response.ReservationResponse;
import com.carrental.entity.ReservationStatus;
import com.carrental.service.ReservationService;
import com.carrental.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@Tag(name = "Réservations", description = "API de gestion des réservations")
@SecurityRequirement(name = "Bearer Authentication")
public class ReservationController {
    
    private final ReservationService reservationService;
    private final UserService userService;
    
    public ReservationController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir toutes les réservations")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getAllReservations() {
        List<ReservationResponse> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Obtenir les réservations d'un utilisateur")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getUserReservations(@PathVariable Long userId) {
        List<ReservationResponse> reservations = reservationService.getReservationsByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @GetMapping("/car/{carId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir les réservations d'une voiture")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getCarReservations(@PathVariable Long carId) {
        List<ReservationResponse> reservations = reservationService.getReservationsByCar(carId);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir les réservations par statut")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getReservationsByStatus(@PathVariable ReservationStatus status) {
        List<ReservationResponse> reservations = reservationService.getReservationsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Obtenir une réservation par ID")
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservationById(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(ApiResponse.success(reservation));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Créer une nouvelle réservation")
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse reservation = reservationService.createReservation(request);
        return ResponseEntity.ok(ApiResponse.created(reservation));
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier le statut d'une réservation")
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        ReservationResponse reservation = reservationService.updateReservationStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Statut de la réservation mis à jour", reservation));
    }
    
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Annuler une réservation")
    public ResponseEntity<ApiResponse<ReservationResponse>> cancelReservation(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.cancelReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Réservation annulée avec succès", reservation));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une réservation")
    public ResponseEntity<ApiResponse<Void>> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.ok(ApiResponse.success("Réservation supprimée avec succès", null));
    }
    
    @GetMapping("/available-dates/{carId}")
    @Operation(summary = "Obtenir les dates disponibles pour une voiture")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableDates(@PathVariable Long carId) {
        List<String> availableDates = reservationService.getAvailableDates(carId);
        return ResponseEntity.ok(ApiResponse.success(availableDates));
    }
    
    @GetMapping("/check-availability/{carId}")
    @Operation(summary = "Vérifier la disponibilité d'une voiture")
    public ResponseEntity<ApiResponse<Boolean>> checkAvailability(
            @PathVariable Long carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        boolean available = reservationService.isCarAvailable(carId, startDate.toString(), endDate.toString());
        return ResponseEntity.ok(ApiResponse.success(available));
    }
    
    @GetMapping("/my-reservations")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Obtenir mes réservations")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getMyReservations() {
        com.carrental.dto.response.UserResponse currentUser = userService.getCurrentUserProfile();
        List<ReservationResponse> reservations = reservationService.getReservationsByUser(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
}