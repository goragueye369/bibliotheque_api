package com.bibliotheque.controller;

import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Reservation;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/reservations")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private LivreService livreService;
    
    // Page du formulaire de réservation
    @GetMapping("/form/{livreId}")
    public String reservationForm(@PathVariable Long livreId, Model model, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return "redirect:/login";
        }
        
        Livre livre = livreService.findById(livreId);
        model.addAttribute("livre", livre);
        model.addAttribute("utilisateur", session.getAttribute("utilisateur"));
        
        // Calculer la position dans la file d'attente si le livre est indisponible
        if (!livre.isDisponible()) {
            int position = reservationService.getPositionFileAttente(livreId, utilisateurId);
            model.addAttribute("positionFileAttente", position);
        }
        
        return "reservation-form-simple";
    }
    
    // Réserver un livre
    @PostMapping("/reserver/{livreId}")
    public String reserverLivre(@PathVariable Long livreId, 
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = (Long) session.getAttribute("utilisateurId");
            if (utilisateurId == null) {
                return "redirect:/login";
            }
            
            Reservation reservation = reservationService.creerReservation(livreId, utilisateurId);
            
            if (reservation.getStatut().name().equals("EN_COURS")) {
                redirectAttributes.addAttribute("success", "Livre réservé avec succès !");
            } else {
                int position = reservationService.getPositionFileAttente(livreId, utilisateurId);
                redirectAttributes.addAttribute("info", "Vous êtes position " + position + " dans la file d'attente");
            }
            
            return "redirect:/mes-reservations";
            
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
            return "redirect:/reservations/form/" + livreId;
        }
    }
    
    // Retourner un livre
    @PostMapping("/retourner/{reservationId}")
    public String retournerLivre(@PathVariable Long reservationId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            reservationService.terminerReservation(reservationId);
            redirectAttributes.addAttribute("success", "Livre retourné avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
        }
        
        return "redirect:/mes-reservations";
    }
    
    // Annuler une réservation
    @PostMapping("/annuler/{reservationId}")
    public String annulerReservation(@PathVariable Long reservationId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            reservationService.annulerReservation(reservationId);
            redirectAttributes.addAttribute("success", "Réservation annulée avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
        }
        
        return "redirect:/mes-reservations";
    }
    
    // Voir mes réservations
    @GetMapping("/mes-reservations")
    public String mesReservations(Model model, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("utilisateur", session.getAttribute("utilisateur"));
        model.addAttribute("reservations", reservationService.getReservationsUtilisateur(utilisateurId));
        
        return "mes-reservations";
    }
    
    // Voir les détails d'une réservation
    @GetMapping("/details/{reservationId}")
    public String detailsReservation(@PathVariable Long reservationId,
                                    Model model,
                                    HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return "redirect:/login";
        }
        
        // TODO: Récupérer la réservation et vérifier qu'elle appartient à l'utilisateur
        // Reservation reservation = reservationService.findById(reservationId);
        // model.addAttribute("reservation", reservation);
        
        return "reservation-details";
    }
    
    // API pour vérifier la disponibilité d'un livre
    @GetMapping("/api/disponibilite/{livreId}")
    @ResponseBody
    public String checkDisponibilite(@PathVariable Long livreId) {
        boolean estReserve = reservationService.estLivreReserve(livreId);
        return estReserve ? "reserve" : "disponible";
    }
    
    // API pour obtenir la position dans la file d'attente
    @GetMapping("/api/position/{livreId}")
    @ResponseBody
    public int getPositionFileAttente(@PathVariable Long livreId, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return -1;
        }
        return reservationService.getPositionFileAttente(livreId, utilisateurId);
    }
}
