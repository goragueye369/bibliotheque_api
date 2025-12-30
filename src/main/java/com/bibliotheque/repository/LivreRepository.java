package com.bibliotheque.repository;

import com.bibliotheque.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {
    
    // Recherche par titre (insensible à la casse)
    List<Livre> findByTitreContainingIgnoreCase(String titre);
    
    // Livres disponibles
    List<Livre> findByDisponibleTrue();
    
    // NOUVELLES méthodes à ajouter
    List<Livre> findByGenreContainingIgnoreCase(String genre);
    
    List<Livre> findByAuteurId(Long auteurId);
    
    // Optionnel : autres méthodes utiles
    List<Livre> findByAnneePublication(Integer annee);
    
    List<Livre> findByIsbn(String isbn);
    
    // Nouvelles méthodes pour la page d'accueil
    long countByDisponible(boolean disponible);
    
    List<Livre> findTop10ByOrderByAnneePublicationDesc();
    
    @Query("SELECT l FROM Livre l WHERE l.titre LIKE %:query% OR " +
           "l.isbn = :query OR l.auteur.nom LIKE %:query% OR l.auteur.prenom LIKE %:query%")
    List<Livre> searchBooks(@Param("query") String query);
    
    // Méthodes de statistiques optimisées avec SQL
    @Query("SELECT COUNT(l) FROM Livre l")
    long countTotalLivres();
    
    @Query("SELECT COUNT(l) FROM Livre l WHERE l.disponible = true")
    long countLivresDisponibles();
    
    @Query("SELECT l.genre, COUNT(l) FROM Livre l GROUP BY l.genre")
    List<Object[]> countLivresParGenre();
    
    @Query("SELECT a.nom, a.prenom, COUNT(l) FROM Livre l JOIN l.auteur a GROUP BY a.id, a.nom, a.prenom ORDER BY COUNT(l) DESC")
    List<Object[]> countLivresParAuteur();
}