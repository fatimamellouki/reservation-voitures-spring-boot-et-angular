package com.carrental.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PaymentRequest {
    
    @NotNull(message = "L'ID de réservation est obligatoire")
    private Long reservationId;
    
    @NotNull(message = "Le montant est obligatoire")
    private BigDecimal montant;
    
    @NotBlank(message = "Le mode de paiement est obligatoire")
    private String modePaiement;
    
    private String carteNumero;
    private String carteExpiration;
    private String carteCvv;
    private String carteNom;
    private String paypalEmail;

    // Getters and Setters
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public String getCarteNumero() { return carteNumero; }
    public void setCarteNumero(String carteNumero) { this.carteNumero = carteNumero; }

    public String getCarteExpiration() { return carteExpiration; }
    public void setCarteExpiration(String carteExpiration) { this.carteExpiration = carteExpiration; }

    public String getCarteCvv() { return carteCvv; }
    public void setCarteCvv(String carteCvv) { this.carteCvv = carteCvv; }

    public String getCarteNom() { return carteNom; }
    public void setCarteNom(String carteNom) { this.carteNom = carteNom; }

    public String getPaypalEmail() { return paypalEmail; }
    public void setPaypalEmail(String paypalEmail) { this.paypalEmail = paypalEmail; }
}