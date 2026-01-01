package com.bibliotheque.model;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
public class Tag {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nom", nullable = false, unique = true)
    private String nom;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "couleur")
    private String couleur; // Pour l'affichage style
    
    @ManyToMany(mappedBy = "tags")
    private Set<Livre> livres = new HashSet<>();
    
    // Constructeurs
    public Tag() {}
    
    public Tag(String nom) {
        this.nom = nom;
    }
    
    public Tag(String nom, String description, String couleur) {
        this.nom = nom;
        this.description = description;
        this.couleur = couleur;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCouleur() {
        return couleur;
    }
    
    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }
    
    public Set<Livre> getLivres() {
        return livres;
    }
    
    public void setLivres(Set<Livre> livres) {
        this.livres = livres;
    }
    
    // Méthodes utilitaires
    public void addLivre(Livre livre) {
        livres.add(livre);
        livre.getTags().add(this);
    }
    
    public void removeLivre(Livre livre) {
        livres.remove(livre);
        livre.getTags().remove(this);
    }
    
    public int getNombreLivres() {
        return livres.size();
    }
    
    @Override
    public String toString() {
        return nom;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return nom != null ? nom.equals(tag.nom) : tag.nom == null;
    }
    
    @Override
    public int hashCode() {
        return nom != null ? nom.hashCode() : 0;
    }
}
