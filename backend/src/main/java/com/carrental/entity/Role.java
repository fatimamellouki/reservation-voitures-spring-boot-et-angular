package com.carrental.entity;

public enum Role {
    USER("Utilisateur"),
    ADMIN("Administrateur"),
    SUPER_ADMIN("Super Administrateur");
    
    private final String label;
    
    Role(String label) {
        this.label = label;
    }
    
    public String getLabel() {
        return label;
    }
}