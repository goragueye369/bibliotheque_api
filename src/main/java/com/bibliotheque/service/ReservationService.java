package com.bibliotheque.service;

import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Reservation;
import com.bibliotheque.model.StatutReservation;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private LivreService livreService;
    
    // Créer une réservation
    public Reservation creerReservation(Long livreId, Long utilisateurId) {
        System.out.println("DEBUG: Création réservation - livreId=" + livreId + ", utilisateurId=" + utilisateurId);
        
        Livre livre = livreService.findById(livreId);
        
        // Récupérer l'utilisateur existant au lieu d'en créer un nouveau
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);
        
        // Vérifier si l'utilisateur n'a pas déjà une réservation active pour ce livre
        boolean dejaReserve = reservationRepository.existsByLivreAndUtilisateurActif(livreId, utilisateurId);
        System.out.println("DEBUG: déjàReserve=" + dejaReserve);
        
        if (dejaReserve) {
            throw new RuntimeException("Vous avez déjà une réservation pour ce livre");
        }
        
        Reservation reservation = new Reservation(livre, utilisateur);
        
        // Si le livre est disponible, démarrer la réservation immédiatement
        if (livre.isDisponible()) {
            reservation.demarrer();
        }
        
        Reservation savedReservation = reservationRepository.save(reservation);
        System.out.println("DEBUG: Réservation sauvegardée avec ID=" + savedReservation.getId());
        
        return savedReservation;
    }
    
    // Confirmer une réservation (quand le livre devient disponible)
    public Reservation confirmerReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new RuntimeException("Cette réservation n'est pas en attente");
        }
        
        reservation.demarrer();
        return reservationRepository.save(reservation);
    }
    
    // Terminer une réservation (retour du livre)
    public Reservation terminerReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        if (reservation.getStatut() != StatutReservation.EN_COURS) {
            throw new RuntimeException("Cette réservation n'est pas en cours");
        }
        
        reservation.terminer();
        
        // Traiter la prochaine réservation en attente
        traiterProchaineReservation(reservation.getLivre().getId());
        
        return reservationRepository.save(reservation);
    }
    
    // Annuler une réservation
    public Reservation annulerReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        reservation.annuler();
        return reservationRepository.save(reservation);
    }
    
    // Traiter automatiquement la prochaine réservation en attente
    private void traiterProchaineReservation(Long livreId) {
        Optional<Reservation> prochaineReservation = reservationRepository.findProchaineReservationEnAttente(livreId);
        if (prochaineReservation.isPresent()) {
            confirmerReservation(prochaineReservation.get().getId());
            // TODO: Envoyer une notification à l'utilisateur
        }
    }
    
    // Obtenir les réservations d'un utilisateur
    public List<Reservation> getReservationsUtilisateur(Long utilisateurId) {
        System.out.println("DEBUG: Récupération réservations pour utilisateurId=" + utilisateurId);
        List<Reservation> reservations = reservationRepository.findByUtilisateurIdOrderByDateReservationDesc(utilisateurId);
        System.out.println("DEBUG: Nombre de réservations trouvées=" + reservations.size());
        return reservations;
    }
    
    // Obtenir la file d'attente pour un livre
    public List<Reservation> getFileAttente(Long livreId) {
        return reservationRepository.findFileAttente(livreId);
    }
    
    // Obtenir les réservations actives
    public List<Reservation> getReservationsActives() {
        return reservationRepository.findReservationsActives();
    }
    
    // Méthodes pour l'administration
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
    
    public List<Reservation> getReservationsEnCours() {
        return reservationRepository.findByStatut(StatutReservation.EN_COURS);
    }
    
    public List<Reservation> getReservationsEnAttente() {
        return reservationRepository.findByStatut(StatutReservation.EN_ATTENTE);
    }
    
    public List<Reservation> getReservationsTerminees() {
        return reservationRepository.findByStatut(StatutReservation.TERMINEE);
    }
    
    public long countReservationsActives() {
        return reservationRepository.countReservationsActives();
    }
    
    // Obtenir les réservations en retard
    public List<Reservation> getReservationsEnRetard() {
        return reservationRepository.findReservationsEnRetard(LocalDateTime.now());
    }
    
    // Statistiques
    public long getNombreReservationsActives() {
        return reservationRepository.countByStatut(StatutReservation.EN_COURS);
    }
    
    public long getNombreReservationsEnAttente() {
        return reservationRepository.countByStatut(StatutReservation.EN_ATTENTE);
    }
    
    public long getNombreReservationsTerminees() {
        return reservationRepository.countByStatut(StatutReservation.TERMINEE);
    }
    
    // Vérifier si un livre est réservé
    public boolean estLivreReserve(Long livreId) {
        List<Reservation> reservations = reservationRepository.findByLivreId(livreId);
        return reservations.stream()
                .anyMatch(r -> r.getStatut() == StatutReservation.EN_COURS);
    }
    
    // Obtenir la position d'un utilisateur dans la file d'attente
    public int getPositionFileAttente(Long livreId, Long utilisateurId) {
        List<Reservation> fileAttente = getFileAttente(livreId);
        for (int i = 0; i < fileAttente.size(); i++) {
            if (fileAttente.get(i).getUtilisateur().getId().equals(utilisateurId)) {
                return i + 1; // Position commence à 1
            }
        }
        return -1; // Pas dans la file d'attente
    }
}
