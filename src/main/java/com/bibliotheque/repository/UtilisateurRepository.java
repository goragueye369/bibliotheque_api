package com.bibliotheque.repository;

import com.bibliotheque.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    Optional<Utilisateur> findByEmail(String email);
    
    Optional<Utilisateur> findByUsername(String username);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    @Query("SELECT u FROM Utilisateur u WHERE u.email = :emailOrUsername OR u.username = :emailOrUsername")
    Optional<Utilisateur> findByEmailOrUsername(@Param("emailOrUsername") String emailOrUsername);
    
    // Méthodes pour l'administration
    List<Utilisateur> findByActifTrue();
    
    List<Utilisateur> findByRole(String role);
    
    @Query("SELECT COUNT(u) FROM Utilisateur u WHERE u.actif = true")
    long countActifs();
    
    @Query("SELECT COUNT(u) FROM Utilisateur u WHERE u.role = :role")
    long countByRole(@Param("role") String role);
}
