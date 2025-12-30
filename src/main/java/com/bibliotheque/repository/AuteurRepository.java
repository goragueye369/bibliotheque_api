package com.bibliotheque.repository;

import com.bibliotheque.model.Auteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuteurRepository extends JpaRepository<Auteur, Long> {
    
    // Recherche par nom ou prénom (insensible à la casse)
    List<Auteur> findByNomContainingIgnoreCase(String nom);
    
    List<Auteur> findByPrenomContainingIgnoreCase(String prenom);
    
    // NOUVELLES méthodes à ajouter
    List<Auteur> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
    
    List<Auteur> findByNationaliteContainingIgnoreCase(String nationalite);
    
    // Optionnel : recherche par nom complet
    default List<Auteur> findByNomComplet(String nomComplet) {
        return findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(nomComplet, nomComplet);
    }
    
    // Méthode de comptage optimisée
    @Query("SELECT COUNT(a) FROM Auteur a")
    long countTotalAuteurs();
}