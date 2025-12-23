package com.bibliotheque.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity
@Table(name = "auteurs")
public class Auteur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false)
    private String prenom;
    
    private String nationalite;
    
    @OneToMany(mappedBy = "auteur")
    @JsonIgnore
    private List<Livre> livres;
    
    // Constructeurs
    public Auteur() {}
    
    public Auteur(String nom, String prenom, String nationalite) {
        this.nom = nom;
        this.prenom = prenom;
        this.nationalite = nationalite;
    }
    
    // GETTERS
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getNationalite() { return nationalite; }
    public List<Livre> getLivres() { return livres; }
    
    // SETTERS
    public void setId(Long id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }
    public void setLivres(List<Livre> livres) { this.livres = livres; }
}