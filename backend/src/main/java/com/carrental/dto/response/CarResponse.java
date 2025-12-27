package com.carrental.dto.response;

import com.carrental.entity.CarStatus;
import java.math.BigDecimal;

public class CarResponse {
    private Long id;
    private String marque;
    private String modele;
    private String type;
    private String plaque;
    private String couleur;
    private Integer annee;
    private BigDecimal prixParJour;
    private CarStatus statut;
    private String imageUrl;
    private String description;
    private Boolean disponible;
    private String options;
    private Integer nombreReservations;

    public CarResponse() {}

    // Constructor from Car entity
    public CarResponse(com.carrental.entity.Car car) {
        this.id = car.getId();
        this.marque = car.getMarque();
        this.modele = car.getModele();
        this.type = car.getType();
        this.plaque = car.getPlaque();
        this.couleur = car.getCouleur();
        this.annee = car.getAnnee();
        this.prixParJour = car.getPrixParJour();
        this.statut = car.getStatut();
        this.imageUrl = car.getImageUrl();
        this.description = car.getDescription();
        this.disponible = car.isDisponible();
        this.options = car.getOptions();
        this.nombreReservations = car.getReservations() != null ? car.getReservations().size() : 0;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPlaque() { return plaque; }
    public void setPlaque(String plaque) { this.plaque = plaque; }

    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }

    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }

    public BigDecimal getPrixParJour() { return prixParJour; }
    public void setPrixParJour(BigDecimal prixParJour) { this.prixParJour = prixParJour; }

    public CarStatus getStatut() { return statut; }
    public void setStatut(CarStatus statut) { this.statut = statut; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }

    public Integer getNombreReservations() { return nombreReservations; }
    public void setNombreReservations(Integer nombreReservations) { this.nombreReservations = nombreReservations; }
}