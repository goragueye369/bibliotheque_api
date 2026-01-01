package com.bibliotheque.repository;

import com.bibliotheque.model.Avis;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvisRepository extends JpaRepository<Avis, Long> {
    
    // Recherches par livre
    List<Avis> findByLivreId(Long livreId);
    List<Avis> findByLivreIdOrderByDateAvisDesc(Long livreId);
    
    // Recherches par utilisateur
    List<Avis> findByUtilisateurId(Long utilisateurId);
    List<Avis> findByUtilisateurIdOrderByDateAvisDesc(Long utilisateurId);
    
    // Avis approuvés
    @Query("SELECT a FROM Avis a WHERE a.livre.id = :livreId AND a.approuve = true ORDER BY a.dateAvis DESC")
    List<Avis> findAvisApprouvesByLivre(@Param("livreId") Long livreId);
    
    // Vérifier si un utilisateur a déjà donné un avis pour ce livre
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Avis a WHERE a.livre.id = :livreId AND a.utilisateur.id = :utilisateurId")
    boolean existsByLivreAndUtilisateur(@Param("livreId") Long livreId, @Param("utilisateurId") Long utilisateurId);
    
    // Alternative plus simple pour déboguer
    @Query("SELECT a FROM Avis a WHERE a.livre.id = :livreId AND a.utilisateur.id = :utilisateurId")
    java.util.List<Avis> findByLivreAndUtilisateur(@Param("livreId") Long livreId, @Param("utilisateurId") Long utilisateurId);
    
    // Avis en attente de validation
    @Query("SELECT a FROM Avis a WHERE a.approuve = false ORDER BY a.dateAvis DESC")
    List<Avis> findAvisEnAttente();
    
    // Calcul de la note moyenne d'un livre
    @Query("SELECT AVG(a.note) FROM Avis a WHERE a.livre.id = :livreId AND a.approuve = true")
    Double findNoteMoyenneByLivre(@Param("livreId") Long livreId);
    
    // Nombre d'avis approuvés pour un livre
    @Query("SELECT COUNT(a) FROM Avis a WHERE a.livre.id = :livreId AND a.approuve = true")
    long countAvisApprouvesByLivre(@Param("livreId") Long livreId);
    
    // Méthodes pour l'administration
    List<Avis> findByApprouveTrue();
    
    List<Avis> findByApprouveFalse();
    
    long countByApprouveTrue();
    
    long countByApprouveFalse();
    
    // Distribution des notes pour un livre
    @Query("SELECT a.note, COUNT(a) FROM Avis a WHERE a.livre.id = :livreId AND a.approuve = true GROUP BY a.note ORDER BY a.note")
    List<Object[]> findDistributionNotesByLivre(@Param("livreId") Long livreId);
    
    // Avis récents - utilisation de Pageable pour la limite
    @Query("SELECT a FROM Avis a WHERE a.approuve = true ORDER BY a.dateAvis DESC")
    List<Avis> findAvisRecents(Pageable pageable);
    
    // Statistiques
    @Query("SELECT COUNT(a) FROM Avis a WHERE a.approuve = true")
    long countAvisApprouves();
    
    @Query("SELECT COUNT(a) FROM Avis a WHERE a.approuve = false")
    long countAvisEnAttenteValidation();
}
