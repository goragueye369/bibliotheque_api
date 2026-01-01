package com.bibliotheque.repository;

import com.bibliotheque.model.Reservation;
import com.bibliotheque.model.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Recherches par utilisateur
    List<Reservation> findByUtilisateurId(Long utilisateurId);
    List<Reservation> findByUtilisateurIdOrderByDateReservationDesc(Long utilisateurId);
    
    // Recherches par livre
    List<Reservation> findByLivreId(Long livreId);
    List<Reservation> findByLivreIdOrderByDateReservationDesc(Long livreId);
    
    // Recherches par statut
    List<Reservation> findByStatut(StatutReservation statut);
    List<Reservation> findByStatutOrderByDateReservationDesc(StatutReservation statut);
    
    // Réservations actives
    @Query("SELECT r FROM Reservation r WHERE r.statut = com.bibliotheque.model.StatutReservation.EN_COURS")
    List<Reservation> findReservationsActives();
    
    // Réservations en attente pour un livre
    @Query("SELECT r FROM Reservation r WHERE r.livre.id = :livreId AND r.statut = com.bibliotheque.model.StatutReservation.EN_ATTENTE ORDER BY r.dateReservation ASC")
    List<Reservation> findFileAttente(@Param("livreId") Long livreId);
    
    // Prochaine réservation en attente pour un livre
    @Query("SELECT r FROM Reservation r WHERE r.livre.id = :livreId AND r.statut = com.bibliotheque.model.StatutReservation.EN_ATTENTE ORDER BY r.dateReservation ASC")
    Optional<Reservation> findProchaineReservationEnAttente(@Param("livreId") Long livreId);
    
    // Vérifier si un utilisateur a déjà réservé ce livre
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.livre.id = :livreId AND r.utilisateur.id = :utilisateurId AND (r.statut = com.bibliotheque.model.StatutReservation.EN_ATTENTE OR r.statut = com.bibliotheque.model.StatutReservation.EN_COURS)")
    boolean existsByLivreAndUtilisateurActif(@Param("livreId") Long livreId, @Param("utilisateurId") Long utilisateurId);
    
    // Réservations en retard
    @Query("SELECT r FROM Reservation r WHERE r.dateFin < :dateNow AND r.statut = com.bibliotheque.model.StatutReservation.EN_COURS")
    List<Reservation> findReservationsEnRetard(@Param("dateNow") LocalDateTime dateNow);
    
    // Méthodes pour l'administration
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.statut = com.bibliotheque.model.StatutReservation.EN_COURS")
    long countReservationsActives();
    
    // Statistiques
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut")
    long countByStatut(@Param("statut") StatutReservation statut);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.dateReservation BETWEEN :debut AND :fin")
    long countReservationsPeriode(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
    
    // Réservations par utilisateur dans une période
    @Query("SELECT r FROM Reservation r WHERE r.utilisateur.id = :utilisateurId AND r.dateReservation BETWEEN :debut AND :fin ORDER BY r.dateReservation DESC")
    List<Reservation> findReservationsUtilisateurPeriode(@Param("utilisateurId") Long utilisateurId, 
                                                        @Param("debut") LocalDateTime debut, 
                                                        @Param("fin") LocalDateTime fin);
}
