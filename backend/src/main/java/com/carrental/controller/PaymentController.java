package com.carrental.controller;

import com.carrental.dto.request.PaymentRequest;
import com.carrental.dto.response.ApiResponse;
import com.carrental.dto.response.PaymentResponse;
import com.carrental.entity.PaymentStatus;
import com.carrental.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@Tag(name = "Paiements", description = "API de gestion des paiements")
@SecurityRequirement(name = "Bearer Authentication")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir tous les paiements")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        List<PaymentResponse> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success(payments));
    }
    
    @GetMapping("/reservation/{reservationId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Obtenir le paiement d'une réservation")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByReservation(@PathVariable Long reservationId) {
        PaymentResponse payment = paymentService.getPaymentByReservation(reservationId);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Obtenir un paiement par ID")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        PaymentResponse payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir les paiements par statut")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByStatus(@PathVariable PaymentStatus status) {
        List<PaymentResponse> payments = paymentService.getPaymentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Effectuer un paiement")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse payment = paymentService.processPayment(request);
        return ResponseEntity.ok(ApiResponse.created(payment));
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Modifier le statut d'un paiement")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus status) {
        PaymentResponse payment = paymentService.updatePaymentStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Statut du paiement mis à jour", payment));
    }
    
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Effectuer un remboursement")
    public ResponseEntity<ApiResponse<PaymentResponse>> processRefund(@PathVariable Long id) {
        PaymentResponse payment = paymentService.processRefund(id);
        return ResponseEntity.ok(ApiResponse.success("Remboursement effectué avec succès", payment));
    }
    
    @GetMapping("/revenue/total")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir le revenu total")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenue() {
        BigDecimal revenue = paymentService.calculateTotalRevenue();
        return ResponseEntity.ok(ApiResponse.success(revenue));
    }
    
    @GetMapping("/revenue/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir le revenu mensuel")
    public ResponseEntity<ApiResponse<BigDecimal>> getMonthlyRevenue() {
        BigDecimal revenue = paymentService.calculateMonthlyRevenue();
        return ResponseEntity.ok(ApiResponse.success(revenue));
    }
}