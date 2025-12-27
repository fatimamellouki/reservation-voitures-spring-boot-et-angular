package com.carrental.entity;

public enum PaymentStatus {
    EN_ATTENTE("En attente"),
    PAYE("Payé"),
    ECHEC("Échec"),
    REMBOURSE("Remboursé");
    
    private final String label;
    
    PaymentStatus(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}