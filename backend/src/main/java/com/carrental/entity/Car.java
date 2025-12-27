package com.carrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cars")
public class Car {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "La marque est obligatoire")
    @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères")
    @Column(nullable = false)
    private String marque;
    
    @NotBlank(message = "Le modèle est obligatoire")
    @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères")
    @Column(nullable = false)
    private String modele;
    
    @NotBlank(message = "Le type est obligatoire")
    @Size(max = 30, message = "Le type ne doit pas dépasser 30 caractères")
    @Column(nullable = false)
    private String type;
    
    @NotBlank(message = "La plaque d'immatriculation est obligatoire")
    @Size(max = 20, message = "La plaque ne doit pas dépasser 20 caractères")
    @Column(unique = true, nullable = false)
    private String plaque;
    
    @NotBlank(message = "La couleur est obligatoire")
    @Size(max = 20, message = "La couleur ne doit pas dépasser 20 caractères")
    @Column(nullable = false)
    private String couleur;
    
    @Column(nullable = false)
    private Integer annee;
    
    @Column(name = "prix_par_jour", nullable = false)
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix par jour doit être supérieur à 0")
    private BigDecimal prixParJour;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarStatus statut = CarStatus.DISPONIBLE;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private Boolean disponible = true;
    
    @Column(length = 1000)
    private String options;
    
    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations = new ArrayList<>();
    
    // Constructors
    public Car() {
        this.statut = CarStatus.DISPONIBLE;
        this.disponible = true;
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
    
    public Boolean isDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }
    
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    
    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}