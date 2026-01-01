package com.bibliotheque.model;

public enum StatutReservation {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    TERMINEE("Terminée"),
    ANNULEE("Annulée"),
    RETARD("Retard");
    
    private final String libelle;
    
    StatutReservation(String libelle) {
        this.libelle = libelle;
    }
    
    public String getLibelle() {
        return libelle;
    }
}
