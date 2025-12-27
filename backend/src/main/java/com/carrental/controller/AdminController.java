package com.carrental.controller;

import com.carrental.dto.response.AdminDashboardResponse;
import com.carrental.dto.response.ApiResponse;
import com.carrental.dto.response.UserResponse;
import com.carrental.entity.Role;
import com.carrental.service.AdminService;
import com.carrental.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration", description = "API d'administration du système")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminController {
    
    private final AdminService adminService;
    private final UserService userService;
    
    public AdminController(AdminService adminService, UserService userService) {
        this.adminService = adminService;
        this.userService = userService;
    }
    
    @GetMapping("/dashboard")
    @Operation(summary = "Obtenir les statistiques du tableau de bord")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        AdminDashboardResponse dashboardStats = adminService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(dashboardStats));
    }
    
    @GetMapping("/users")
    @Operation(summary = "Obtenir tous les utilisateurs")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @GetMapping("/users/{id}")
    @Operation(summary = "Obtenir un utilisateur par ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @PutMapping("/users/{id}/role")
    @Operation(summary = "Modifier le rôle d'un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @RequestParam Role role) {
        UserResponse user = userService.updateUserRole(id, role);
        return ResponseEntity.ok(ApiResponse.success("Rôle mis à jour avec succès", user));
    }
    
    @PutMapping("/users/{id}/status")
    @Operation(summary = "Activer/désactiver un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        UserResponse user = userService.updateUserStatus(id, enabled);
        String message = enabled ? "Utilisateur activé" : "Utilisateur désactivé";
        return ResponseEntity.ok(ApiResponse.success(message, user));
    }
    
    @DeleteMapping("/users/{id}")
    @Operation(summary = "Supprimer un utilisateur")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("Utilisateur supprimé avec succès", null));
    }
    
    @GetMapping("/reports/reservations")
    @Operation(summary = "Générer un rapport des réservations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReservationReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> report = adminService.generateReservationReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(report));
    }
    
    @GetMapping("/reports/payments")
    @Operation(summary = "Générer un rapport des paiements")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPaymentReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> report = adminService.generatePaymentReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(report));
    }
    
    @GetMapping("/revenue")
    @Operation(summary = "Obtenir les statistiques de revenus")
    public ResponseEntity<ApiResponse<Map<String, java.math.BigDecimal>>> getRevenueStats(
            @RequestParam(required = false, defaultValue = "monthly") String period) {
        Map<String, java.math.BigDecimal> revenueStats = adminService.getRevenueStatistics(period);
        return ResponseEntity.ok(ApiResponse.success(revenueStats));
    }
    
    @GetMapping("/users/search")
    @Operation(summary = "Rechercher des utilisateurs")
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchUsers(
            @RequestParam String keyword) {
        List<UserResponse> users = userService.searchUsers(keyword);
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}