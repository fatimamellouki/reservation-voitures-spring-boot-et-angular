package com.carrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "La réservation est obligatoire")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;
    
    @NotNull(message = "Le montant est obligatoire")
    @Column(nullable = false)
    private BigDecimal montant;
    
    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus statut = PaymentStatus.EN_ATTENTE;
    
    @Column(name = "mode_paiement", nullable = false)
    private String modePaiement;
    
    @Column(name = "transaction_id", unique = true)
    private String transactionId;
    
    @Column(length = 500)
    private String details;
    
    @PrePersist
    protected void onCreate() {
        if (datePaiement == null) {
            datePaiement = LocalDateTime.now();
        }
    }
    
    // Constructors
    public Payment() {
        this.datePaiement = LocalDateTime.now();
        this.statut = PaymentStatus.EN_ATTENTE;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    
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