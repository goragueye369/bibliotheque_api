package com.bibliotheque.controller;

import com.bibliotheque.model.Avis;
import com.bibliotheque.model.Livre;
import com.bibliotheque.service.AvisService;
import com.bibliotheque.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/avis")
public class AvisController {
    
    @Autowired
    private AvisService avisService;
    
    @Autowired
    private LivreService livreService;
    
    // Page du formulaire d'avis
    @GetMapping("/form/{livreId}")
    public String avisForm(@PathVariable Long livreId, Model model, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return "redirect:/login";
        }
        
        Livre livre = livreService.findById(livreId);
        model.addAttribute("livre", livre);
        
        return "avis-form";
    }
    
    // Donner un avis pour un livre
    @PostMapping("/ajouter")
    public String ajouterAvis(@RequestParam Long livreId,
                             @RequestParam Integer note,
                             @RequestParam String commentaire,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            Long utilisateurId = (Long) session.getAttribute("utilisateurId");
            if (utilisateurId == null) {
                return "redirect:/login";
            }
            
            avisService.creerAvis(livreId, utilisateurId, note, commentaire);
            redirectAttributes.addAttribute("success", "Votre avis a été soumis et est en attente de validation !");
            
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
            return "redirect:/avis/form/" + livreId;
        }
        
        return "redirect:/livres/" + livreId;
    }
    
    // Approuver un avis (admin)
    @PostMapping("/approuver/{avisId}")
    public String approuverAvis(@PathVariable Long avisId,
                               RedirectAttributes redirectAttributes) {
        try {
            avisService.approuverAvis(avisId);
            redirectAttributes.addAttribute("success", "Avis approuvé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/avis-en-attente";
    }
    
    // Refuser un avis (admin)
    @PostMapping("/refuser/{avisId}")
    public String refuserAvis(@PathVariable Long avisId,
                              RedirectAttributes redirectAttributes) {
        try {
            avisService.refuserAvis(avisId);
            redirectAttributes.addAttribute("success", "Avis refusé !");
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/avis-en-attente";
    }
    
    // Supprimer un avis (admin)
    @PostMapping("/supprimer/{avisId}")
    public String supprimerAvis(@PathVariable Long avisId,
                                RedirectAttributes redirectAttributes) {
        try {
            avisService.supprimerAvis(avisId);
            redirectAttributes.addAttribute("success", "Avis supprimé avec succès !");
        } catch (RuntimeException e) {
            redirectAttributes.addAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/avis-en-attente";
    }
    
    // Voir les avis en attente (admin)
    @GetMapping("/admin/avis-en-attente")
    public String avisEnAttente(Model model, HttpSession session) {
        // TODO: Vérifier si l'utilisateur est admin
        List<Avis> avisEnAttente = avisService.getAvisEnAttente();
        model.addAttribute("avisEnAttente", avisEnAttente);
        
        return "admin/avis-en-attente";
    }
    
    // Page "Mes Avis"
    @GetMapping("/mes-avis")
    public String mesAvis(Model model, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("utilisateur", session.getAttribute("utilisateur"));
        model.addAttribute("avis", avisService.getAvisByUtilisateur(utilisateurId));
        
        return "mes-avis";
    }
    
    // API pour vérifier si l'utilisateur peut donner un avis
    @GetMapping("/api/peut-avis/{livreId}")
    @ResponseBody
    public boolean peutDonnerAvis(@PathVariable Long livreId, HttpSession session) {
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");
        if (utilisateurId == null) {
            return false;
        }
        return avisService.peutDonnerAvis(livreId, utilisateurId);
    }
    
    // API pour obtenir la note moyenne d'un livre
    @GetMapping("/api/note-moyenne/{livreId}")
    @ResponseBody
    public double getNoteMoyenne(@PathVariable Long livreId) {
        return avisService.getNoteMoyenne(livreId);
    }
}
