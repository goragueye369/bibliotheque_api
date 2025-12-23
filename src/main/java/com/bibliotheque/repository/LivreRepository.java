package com.bibliotheque.repository;

import com.bibliotheque.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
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
}