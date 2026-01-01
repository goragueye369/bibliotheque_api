package com.bibliotheque.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;
    
    @Column(name = "date_reservation", nullable = false)
    private LocalDateTime dateReservation;
    
    @Column(name = "date_debut")
    private LocalDateTime dateDebut;
    
    @Column(name = "date_fin")
    private LocalDateTime dateFin;
    
    @Column(name = "date_retour_effectif")
    private LocalDateTime dateRetourEffectif;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReservation statut;
    
    @Column(name = "notes")
    private String notes;
    
    // Constructeurs
    public Reservation() {
        this.dateReservation = LocalDateTime.now();
        this.statut = StatutReservation.EN_ATTENTE;
    }
    
    public Reservation(Livre livre, Utilisateur utilisateur) {
        this();
        this.livre = livre;
        this.utilisateur = utilisateur;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Livre getLivre() {
        return livre;
    }
    
    public void setLivre(Livre livre) {
        this.livre = livre;
    }
    
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
    
    public LocalDateTime getDateReservation() {
        return dateReservation;
    }
    
    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }
    
    public LocalDateTime getDateDebut() {
        return dateDebut;
    }
    
    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }
    
    public LocalDateTime getDateFin() {
        return dateFin;
    }
    
    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }
    
    public LocalDateTime getDateRetourEffectif() {
        return dateRetourEffectif;
    }
    
    public void setDateRetourEffectif(LocalDateTime dateRetourEffectif) {
        this.dateRetourEffectif = dateRetourEffectif;
    }
    
    public StatutReservation getStatut() {
        return statut;
    }
    
    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    // Méthodes utilitaires
    public boolean estActive() {
        return statut == StatutReservation.EN_COURS;
    }
    
    public boolean estTerminee() {
        return statut == StatutReservation.TERMINEE;
    }
    
    public boolean estEnAttente() {
        return statut == StatutReservation.EN_ATTENTE;
    }
    
    public void demarrer() {
        this.dateDebut = LocalDateTime.now();
        this.statut = StatutReservation.EN_COURS;
        this.livre.setDisponible(false);
    }
    
    public void terminer() {
        this.dateRetourEffectif = LocalDateTime.now();
        this.statut = StatutReservation.TERMINEE;
        this.livre.setDisponible(true);
    }
    
    // Calculer la position dans la file d'attente
    public Integer getPositionFileAttente() {
        if (statut != StatutReservation.EN_ATTENTE) {
            return null;
        }
        
        // Cette méthode sera implémentée dans le service
        // pour éviter les dépendances circulaires
        return null;
    }
    
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
        this.livre.setDisponible(true);
    }
}
