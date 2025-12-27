package com.carrental.controller;

import com.carrental.dto.request.CarRequest;
import com.carrental.dto.response.ApiResponse;
import com.carrental.dto.response.CarResponse;
import com.carrental.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@Tag(name = "Voitures", description = "API de gestion des voitures")
@SecurityRequirement(name = "Bearer Authentication")
public class CarController {
    
    private final CarService carService;
    
    public CarController(CarService carService) {
        this.carService = carService;
    }
    
    @GetMapping
    @Operation(summary = "Obtenir toutes les voitures")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getAllCars() {
        List<CarResponse> cars = carService.getAllCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @GetMapping("/available")
    @PreAuthorize("permitAll()")
    @Operation(summary = "Obtenir les voitures disponibles")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getAvailableCars() {
        List<CarResponse> cars = carService.getAvailableCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Rechercher des voitures")
    public ResponseEntity<ApiResponse<List<CarResponse>>> searchCars(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        
        List<CarResponse> cars = carService.searchCars(startDate, endDate, type, minPrice, maxPrice);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une voiture par ID")
    public ResponseEntity<ApiResponse<CarResponse>> getCarById(@PathVariable Long id) {
        CarResponse car = carService.getCarById(id);
        return ResponseEntity.ok(ApiResponse.success(car));
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Obtenir les voitures par type")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getCarsByType(@PathVariable String type) {
        List<CarResponse> cars = carService.getCarsByType(type);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
    
    @GetMapping("/{id}/availability")
    @Operation(summary = "Vérifier la disponibilité d'une voiture")
    public ResponseEntity<ApiResponse<Boolean>> checkCarAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        boolean available = carService.checkCarAvailability(id, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(available));
    }
    
@PostMapping
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Créer une voiture")
public ResponseEntity<ApiResponse<CarResponse>> createCar(
        @RequestParam String marque,
        @RequestParam String modele,
        @RequestParam String type,
        @RequestParam Integer annee,
        @RequestParam BigDecimal prixParJour,
        @RequestParam String couleur,
        @RequestParam String plaque,
        @RequestParam String statut,
        @RequestParam(required = false) String description,
        @RequestParam(required = false) String options,
        @RequestPart(required = false) MultipartFile imageUrl) {

    CarRequest carRequest = new CarRequest();
    carRequest.setMarque(marque);
    carRequest.setModele(modele);
    carRequest.setType(type);
    carRequest.setAnnee(annee);
    carRequest.setPrixParJour(prixParJour);
    carRequest.setCouleur(couleur);
    carRequest.setPlaque(plaque);
    carRequest.setStatut(statut);
    carRequest.setDescription(description);
    carRequest.setOptions(options);

    CarResponse car = carService.createCar(carRequest, imageUrl);
    return ResponseEntity.ok(ApiResponse.success("Voiture créée avec succès", car));
}



    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre à jour une voiture")
    public ResponseEntity<ApiResponse<CarResponse>> updateCar(@PathVariable Long id, 
                                                              @Valid @RequestBody CarRequest request) {
        CarResponse car = carService.updateCar(id, request);
        return ResponseEntity.ok(ApiResponse.success("Voiture mise à jour avec succès", car));
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier le statut d'une voiture")
    public ResponseEntity<ApiResponse<CarResponse>> updateCarStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        CarResponse car = carService.updateCarStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour avec succès", car));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une voiture")
    public ResponseEntity<ApiResponse<Void>> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.ok(ApiResponse.success("Voiture supprimée avec succès", null));
    }
}