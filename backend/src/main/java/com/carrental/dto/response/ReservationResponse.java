package com.carrental.dto.response;

import com.carrental.entity.ReservationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private UserResponse user;
    private CarResponse car;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDateTime dateReservation;
    private BigDecimal montantTotal;
    private ReservationStatus statut;
    private String notes;
    private PaymentResponse payment;
    private Integer dureeJours;
    private BigDecimal prixTotal;

    public ReservationResponse() {}

    // Constructor from Reservation entity
    public ReservationResponse(com.carrental.entity.Reservation reservation) {
        this.id = reservation.getId();
        this.user = new UserResponse(reservation.getUser());
        this.car = new CarResponse(reservation.getCar());
        this.dateDebut = reservation.getDateDebut();
        this.dateFin = reservation.getDateFin();
        this.dateReservation = reservation.getDateReservation();
        this.montantTotal = reservation.getMontantTotal();
        this.statut = reservation.getStatut();
        this.notes = reservation.getNotes();
        
        if (reservation.getPayment() != null) {
            this.payment = new PaymentResponse(reservation.getPayment());
        }
        
        // Calculate duration in days
        if (dateDebut != null && dateFin != null) {
            this.dureeJours = (int) java.time.temporal.ChronoUnit.DAYS.between(dateDebut, dateFin);
            if (this.dureeJours == 0) this.dureeJours = 1; // Minimum 1 day
        }
        
        // Calculate total price
        if (montantTotal != null) {
            this.prixTotal = montantTotal;
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }

    public CarResponse getCar() { return car; }
    public void setCar(CarResponse car) { this.car = car; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }

    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }

    public ReservationStatus getStatut() { return statut; }
    public void setStatut(ReservationStatus statut) { this.statut = statut; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public PaymentResponse getPayment() { return payment; }
    public void setPayment(PaymentResponse payment) { this.payment = payment; }

    public Integer getDureeJours() { return dureeJours; }
    public void setDureeJours(Integer dureeJours) { this.dureeJours = dureeJours; }

    public BigDecimal getPrixTotal() { return prixTotal; }
    public void setPrixTotal(BigDecimal prixTotal) { this.prixTotal = prixTotal; }
}