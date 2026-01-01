package com.bibliotheque.model;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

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
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "couverture_url")
    private String couvertureUrl;
    
    @Column(name = "langue")
    private String langue;
    
    @Column(name = "nombre_pages")
    private Integer nombrePages;
    
    @ManyToMany
    @JoinTable(
        name = "livre_tags",
        joinColumns = @JoinColumn(name = "livre_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
    
    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Avis> avis = new HashSet<>();
    
    @OneToMany(mappedBy = "livre", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Reservation> reservations = new HashSet<>();
    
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
    public String getDescription() { return description; }
    public String getCouvertureUrl() { return couvertureUrl; }
    public String getLangue() { return langue; }
    public Integer getNombrePages() { return nombrePages; }
    public Set<Tag> getTags() { return tags; }
    public Set<Avis> getAvis() { return avis; }
    public Set<Reservation> getReservations() { return reservations; }
    
    // SETTERS
    public void setId(Long id) { this.id = id; }
    public void setTitre(String titre) { this.titre = titre; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setAnneePublication(int anneePublication) { this.anneePublication = anneePublication; }
    public void setAuteur(Auteur auteur) { this.auteur = auteur; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public void setDescription(String description) { this.description = description; }
    public void setCouvertureUrl(String couvertureUrl) { this.couvertureUrl = couvertureUrl; }
    public void setLangue(String langue) { this.langue = langue; }
    public void setNombrePages(Integer nombrePages) { this.nombrePages = nombrePages; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }
    public void setAvis(Set<Avis> avis) { this.avis = avis; }
    public void setReservations(Set<Reservation> reservations) { this.reservations = reservations; }
    
    // Méthodes utilitaires
    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getLivres().add(this);
    }
    
    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getLivres().remove(this);
    }
    
    public void addAvis(Avis avis) {
        this.avis.add(avis);
        avis.setLivre(this);
    }
    
    public void removeAvis(Avis avis) {
        this.avis.remove(avis);
        avis.setLivre(null);
    }
    
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.setLivre(this);
    }
    
    public void removeReservation(Reservation reservation) {
        reservations.remove(reservation);
        reservation.setLivre(null);
    }
    
    // Calcul de la note moyenne
    public double getNoteMoyenne() {
        if (avis.isEmpty()) {
            return 0.0;
        }
        return avis.stream()
                .filter(Avis::getApprouve)
                .mapToInt(Avis::getNote)
                .average()
                .orElse(0.0);
    }
    
    public int getNombreAvisApprouves() {
        return (int) avis.stream()
                .filter(Avis::getApprouve)
                .count();
    }
    
    public boolean estReserve() {
        return reservations.stream()
                .anyMatch(r -> r.getStatut() == StatutReservation.EN_COURS);
    }
    
    public Reservation getReservationActive() {
        return reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.EN_COURS)
                .findFirst()
                .orElse(null);
    }
    
    public int getNombreReservationsEnAttente() {
        return (int) reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.EN_ATTENTE)
                .count();
    }
}