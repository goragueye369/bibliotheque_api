package com.bibliotheque.repository;

import com.bibliotheque.model.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    
    // Recherche par nom
    Optional<Tag> findByNom(String nom);
    
    // Recherche par nom contenant
    @Query("SELECT t FROM Tag t WHERE LOWER(t.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<Tag> findByNomContaining(@Param("nom") String nom);
    
    // Tags avec leur nombre de livres
    @Query("SELECT t, COUNT(l) FROM Tag t JOIN t.livres l GROUP BY t.id ORDER BY COUNT(l) DESC")
    List<Object[]> findTagsWithBookCount();
    
    // Tags les plus populaires
    @Query("SELECT t FROM Tag t JOIN t.livres l GROUP BY t.id ORDER BY COUNT(l) DESC")
    List<Tag> findTagsPopulaires();
    
    @Query("SELECT t FROM Tag t JOIN t.livres l GROUP BY t.id ORDER BY COUNT(l) DESC")
    List<Tag> findTopTagsPopulaires(Pageable pageable);
    
    // Tags sans livres
    @Query("SELECT t FROM Tag t WHERE t.livres IS EMPTY")
    List<Tag> findTagsSansLivres();
    
    // Vérifier si un tag existe
    boolean existsByNom(String nom);
    
    // Tags par couleur
    List<Tag> findByCouleur(String couleur);
}
