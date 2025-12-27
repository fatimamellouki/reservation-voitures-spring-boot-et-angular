package com.carrental.dto.response;

import com.carrental.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {
    private Long id;
    private Long reservationId;
    private BigDecimal montant;
    private LocalDateTime datePaiement;
    private PaymentStatus statut;
    private String modePaiement;
    private String transactionId;
    private String details;

    public PaymentResponse() {}

    public PaymentResponse(com.carrental.entity.Payment payment) {
        this.id = payment.getId();
        this.reservationId = payment.getReservation() != null ? payment.getReservation().getId() : null;
        this.montant = payment.getMontant();
        this.datePaiement = payment.getDatePaiement();
        this.statut = payment.getStatut();
        this.modePaiement = payment.getModePaiement();
        this.transactionId = payment.getTransactionId();
        this.details = payment.getDetails();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }

    public PaymentStatus getStatut() { return statut; }
    public void setStatut(PaymentStatus statut) { this.statut = statut; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}