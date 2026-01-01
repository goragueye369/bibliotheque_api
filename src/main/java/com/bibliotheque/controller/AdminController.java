package com.bibliotheque.controller;

import com.bibliotheque.model.Avis;
import com.bibliotheque.model.Reservation;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.AvisService;
import com.bibliotheque.service.ReservationService;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AvisService avisService;
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    // Tableau de bord admin
    @GetMapping("")
    public String dashboard(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        // Statistiques générales
        model.addAttribute("totalUtilisateurs", utilisateurService.countAll());
        model.addAttribute("totalLivres", 0); // TODO: ajouter livreService.countAll()
        model.addAttribute("totalAvis", avisService.countAvisApprouves());
        model.addAttribute("totalReservations", reservationService.countReservationsActives());
        
        return "admin/dashboard";
    }
    
    // Gestion des avis
    @GetMapping("/avis")
    public String gestionAvis(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        // Récupérer tous les avis
        List<Avis> tousAvis = avisService.getAllAvis();
        List<Avis> avisEnAttente = avisService.getAvisEnAttente();
        List<Avis> avisApprouves = avisService.getAvisApprouves();
        List<Avis> avisRefuses = avisService.getAvisRefuses();
        
        model.addAttribute("tousAvis", tousAvis);
        model.addAttribute("avisEnAttente", avisEnAttente);
        model.addAttribute("avisApprouves", avisApprouves);
        model.addAttribute("avisRefuses", avisRefuses);
        
        return "admin/avis-admin";
    }
    
    // Gestion des réservations
    @GetMapping("/reservations")
    public String gestionReservations(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        // Récupérer toutes les réservations
        List<Reservation> toutesReservations = reservationService.getAllReservations();
        List<Reservation> reservationsEnCours = reservationService.getReservationsEnCours();
        List<Reservation> reservationsEnAttente = reservationService.getReservationsEnAttente();
        List<Reservation> reservationsTerminees = reservationService.getReservationsTerminees();
        
        model.addAttribute("toutesReservations", toutesReservations);
        model.addAttribute("reservationsEnCours", reservationsEnCours);
        model.addAttribute("reservationsEnAttente", reservationsEnAttente);
        model.addAttribute("reservationsTerminees", reservationsTerminees);
        
        return "admin/reservations-admin";
    }
    
    // Gestion des utilisateurs
    @GetMapping("/utilisateurs")
    public String gestionUtilisateurs(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        // Récupérer tous les utilisateurs
        List<Utilisateur> tousUtilisateurs = utilisateurService.getAllUtilisateurs();
        List<Utilisateur> utilisateursActifs = utilisateurService.getUtilisateursActifs();
        List<Utilisateur> admins = utilisateurService.getAdmins();
        List<Utilisateur> users = utilisateurService.getUsers();
        
        model.addAttribute("tousUtilisateurs", tousUtilisateurs);
        model.addAttribute("utilisateursActifs", utilisateursActifs);
        model.addAttribute("admins", admins);
        model.addAttribute("users", users);
        
        return "admin/utilisateurs-admin";
    }
    
    // Actions sur les utilisateurs
    @PostMapping("/utilisateurs/desactiver/{id}")
    public String desactiverUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        try {
            utilisateurService.desactiverUtilisateur(id);
            redirectAttributes.addAttribute("success", "Utilisateur désactivé avec succès");
        } catch (Exception e) {
            redirectAttributes.addAttribute("error", "Erreur lors de la désactivation de l'utilisateur");
        }
        
        return "redirect:/admin/utilisateurs";
    }
    
    @PostMapping("/utilisateurs/activer/{id}")
    public String activerUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        try {
            utilisateurService.activerUtilisateur(id);
            redirectAttributes.addAttribute("success", "Utilisateur activé avec succès");
        } catch (Exception e) {
            redirectAttributes.addAttribute("error", "Erreur lors de l'activation de l'utilisateur");
        }
        
        return "redirect:/admin/utilisateurs";
    }
    
    @PostMapping("/utilisateurs/supprimer/{id}")
    public String supprimerUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        try {
            utilisateurService.supprimerUtilisateur(id);
            redirectAttributes.addAttribute("success", "Utilisateur supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addAttribute("error", "Erreur lors de la suppression de l'utilisateur");
        }
        
        return "redirect:/admin/utilisateurs";
    }
    
    // Actions sur les réservations
    @PostMapping("/reservations/terminer/{id}")
    public String terminerReservation(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        try {
            reservationService.terminerReservation(id);
            redirectAttributes.addAttribute("success", "Réservation terminée avec succès");
        } catch (Exception e) {
            redirectAttributes.addAttribute("error", "Erreur lors de la terminaison de la réservation");
        }
        
        return "redirect:/admin/reservations";
    }
    
    @PostMapping("/reservations/notifier/{id}")
    public String notifierUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        
        try {
            // TODO: Implémenter la notification
            redirectAttributes.addAttribute("success", "Utilisateur notifié avec succès");
        } catch (Exception e) {
            redirectAttributes.addAttribute("error", "Erreur lors de la notification");
        }
        
        return "redirect:/admin/reservations";
    }
    
    // Vérifier si l'utilisateur est admin
    private boolean isAdmin(HttpSession session) {
        Boolean isLoggedIn = (Boolean) session.getAttribute("isLoggedIn");
        if (isLoggedIn == null || !isLoggedIn) {
            return false;
        }
        
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        return utilisateur != null && "ADMIN".equals(utilisateur.getRole());
    }
}
