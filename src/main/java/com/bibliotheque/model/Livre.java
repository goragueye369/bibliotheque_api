package com.bibliotheque.model;

import jakarta.persistence.*;

@Entity
@Table(name = "livres")
public class Livre {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false, unique = true)
    private String isbn;
    
    @Column(name = "annee_publication", nullable = false)
    private int anneePublication;
    
    @ManyToOne
    @JoinColumn(name = "auteur_id", nullable = false)
    private Auteur auteur;
    
    @Column(nullable = false)
    private String genre;
    
    @Column(nullable = false)
    private boolean disponible = true;
    
    // Constructeurs
    public Livre() {}
    
    public Livre(String titre, String isbn, int anneePublication, Auteur auteur, String genre) {
        this.titre = titre;
        this.isbn = isbn;
        this.anneePublication = anneePublication;
        this.auteur = auteur;
        this.genre = genre;
    }
    
    // GETTERS
    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getIsbn() { return isbn; }
    public int getAnneePublication() { return anneePublication; }
    public Auteur getAuteur() { return auteur; }
    public String getGenre() { return genre; }
    public boolean isDisponible() { return disponible; }
    
    // SETTERS
    public void setId(Long id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setAnneePublication(int anneePublication) { this.anneePublication = anneePublication; }
    public void setAuteur(Auteur auteur) { this.auteur = auteur; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}