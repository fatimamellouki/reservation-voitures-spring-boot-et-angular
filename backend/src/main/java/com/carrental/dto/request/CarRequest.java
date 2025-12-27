package com.carrental.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CarRequest {

    @NotBlank
    private String marque;

    @NotBlank
    private String modele;

    @NotBlank
    private String type;

    @NotBlank
    private String plaque;

    @NotBlank
    private String couleur;

    @NotNull
    private Integer annee;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal prixParJour;

    @NotBlank
    private String statut;   // ✅ MANQUANT → AJOUTÉ

    private String imageUrl;
    private String description;
    private String options;

    // getters & setters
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

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
}
