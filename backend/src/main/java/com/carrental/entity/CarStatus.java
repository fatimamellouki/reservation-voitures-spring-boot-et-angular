package com.carrental.entity;

public enum CarStatus {
    DISPONIBLE("Disponible"),
    RESERVE("Réservé"),
    EN_MAINTENANCE("En maintenance"),
    HORS_SERVICE("Hors service");
    
    private final String label;
    
    CarStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}