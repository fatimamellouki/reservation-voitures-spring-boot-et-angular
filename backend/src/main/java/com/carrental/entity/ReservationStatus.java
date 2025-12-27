package com.carrental.entity;

public enum ReservationStatus {
    EN_ATTENTE("En attente"),
    CONFIRMEE("Confirmée"),
    ANNULEE("Annulée"),
    TERMINEE("Terminée");
    
    private final String label;
    
    ReservationStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}