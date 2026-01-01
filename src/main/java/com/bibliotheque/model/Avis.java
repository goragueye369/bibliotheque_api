package com.bibliotheque.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "avis")
public class Avis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;
    
    @Column(name = "note", nullable = false)
    private Integer note; // 1 à 5
    
    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;
    
    @Column(name = "date_avis", nullable = false)
    private LocalDateTime dateAvis;
    
    @Column(name = "approuve")
    private Boolean approuve = false;
    
    // Constructeurs
    public Avis() {
        this.dateAvis = LocalDateTime.now();
    }
    
    public Avis(Livre livre, Utilisateur utilisateur, Integer note) {
        this();
        this.livre = livre;
        this.utilisateur = utilisateur;
        this.note = note;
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
    
    public Integer getNote() {
        return note;
    }
    
    public void setNote(Integer note) {
        if (note < 1 || note > 5) {
            throw new IllegalArgumentException("La note doit être entre 1 et 5");
        }
        this.note = note;
    }
    
    public String getCommentaire() {
        return commentaire;
    }
    
    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
    
    public LocalDateTime getDateAvis() {
        return dateAvis;
    }
    
    public void setDateAvis(LocalDateTime dateAvis) {
        this.dateAvis = dateAvis;
    }
    
    public Boolean getApprouve() {
        return approuve;
    }
    
    public void setApprouve(Boolean approuve) {
        this.approuve = approuve;
    }
    
    // Méthodes utilitaires
    public void approuver() {
        this.approuve = true;
    }
    
    public void refuser() {
        this.approuve = false;
    }
    
    public String getEtoiles() {
        StringBuilder etoiles = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= note) {
                etoiles.append("⭐");
            } else {
                etoiles.append("☆");
            }
        }
        return etoiles.toString();
    }
}
