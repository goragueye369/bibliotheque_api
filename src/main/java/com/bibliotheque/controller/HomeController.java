package com.bibliotheque.controller;

import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.AuteurService;
import com.bibliotheque.service.AuthorizationService;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Auteur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private LivreService livreService;
    
    @Autowired
    private AuteurService auteurService;
    
    @Autowired
    private AuthorizationService authorizationService;
    
    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        // Permettre l'accès à l'accueil sans connexion
        boolean isLoggedIn = session.getAttribute("isLoggedIn") != null && (Boolean) session.getAttribute("isLoggedIn");
        
        model.addAttribute("totalLivres", livreService.countAll());
        model.addAttribute("totalAuteurs", auteurService.countAll());
        model.addAttribute("livresDisponibles", livreService.countByDisponible(true));
        model.addAttribute("isLoggedIn", isLoggedIn);
        
        if (isLoggedIn) {
            model.addAttribute("utilisateur", session.getAttribute("utilisateur"));
            model.addAttribute("isAdmin", authorizationService.isAdmin(session));
        }
        
        return "index";
    }
    
    @GetMapping("/livres")
    public String livres(Model model, HttpSession session) {
        if (session.getAttribute("isLoggedIn") == null) {
            return "redirect:/login";
        }
        List<Livre> livres = livreService.getAllLivres();
        boolean isLoggedIn = session.getAttribute("isLoggedIn") != null && (Boolean) session.getAttribute("isLoggedIn");
        
        model.addAttribute("totalLivres", livreService.countAll());
        model.addAttribute("livres", livres);
        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("isAdmin", authorizationService.isAdmin(session));
        
        if (isLoggedIn) {
            model.addAttribute("utilisateur", session.getAttribute("utilisateur"));
        }
        
        return "livres";
    }
    
    @GetMapping("/livres/add")
    public String addLivreForm(Model model, HttpSession session) {
        if (!authorizationService.canAddBooks(session)) {
            return "redirect:/livres?error=permission_denied";
        }
        model.addAttribute("livre", new Livre());
        model.addAttribute("auteurs", auteurService.getAllAuteurs());
        return "livre-add";
    }
    
    @PostMapping("/livres/add")
    public String addLivre(Livre livre, @RequestParam("auteurId") Long auteurId, HttpSession session) {
        if (!authorizationService.canAddBooks(session)) {
            return "redirect:/livres?error=permission_denied";
        }
        Auteur auteur = auteurService.findById(auteurId);
        livre.setAuteur(auteur);
        livreService.save(livre);
        return "redirect:/livres";
    }
    
    @GetMapping("/auteurs")
    public String auteurs(Model model, HttpSession session) {
        if (session.getAttribute("isLoggedIn") == null) {
            return "redirect:/login";
        }
        List<Auteur> auteurs = auteurService.getAllAuteurs();
        model.addAttribute("totalAuteurs", auteurService.countAll());
        model.addAttribute("auteurs", auteurs);
        model.addAttribute("isAdmin", authorizationService.isAdmin(session));
        return "auteurs";
    }
    
    @GetMapping("/auteurs/add")
    public String addAuteurForm(Model model, HttpSession session) {
        if (!authorizationService.canAddAuthors(session)) {
            return "redirect:/auteurs?error=permission_denied";
        }
        model.addAttribute("auteur", new Auteur());
        return "auteur-add";
    }
    
    @PostMapping("/auteurs/add")
    public String addAuteur(Auteur auteur, HttpSession session) {
        if (!authorizationService.canAddAuthors(session)) {
            return "redirect:/auteurs?error=permission_denied";
        }
        auteurService.save(auteur);
        return "redirect:/auteurs";
    }
    
    @GetMapping("/auteurs/{id}")
    public String detailAuteur(@PathVariable Long id, Model model) {
        Auteur auteur = auteurService.findById(id);
        if (auteur == null) {
            return "redirect:/auteurs";
        }
        model.addAttribute("auteur", auteur);
        return "detail-auteur";
    }
    
    @GetMapping("/auteurs/{id}/edit")
    public String editAuteurForm(@PathVariable Long id, Model model) {
        Auteur auteur = auteurService.findById(id);
        if (auteur == null) {
            return "redirect:/auteurs";
        }
        model.addAttribute("auteur", auteur);
        return "auteur-edit";
    }
    
    @PostMapping("/auteurs/{id}/edit")
    public String editAuteur(@PathVariable Long id, Auteur auteur) {
        Auteur existingAuteur = auteurService.findById(id);
        if (existingAuteur == null) {
            return "redirect:/auteurs";
        }
        existingAuteur.setNom(auteur.getNom());
        existingAuteur.setPrenom(auteur.getPrenom());
        existingAuteur.setNationalite(auteur.getNationalite());
        auteurService.save(existingAuteur);
        return "redirect:/auteurs";
    }
    
    @PostMapping("/auteurs/{id}/delete")
    public String deleteAuteur(@PathVariable Long id) {
        auteurService.deleteAuteur(id);
        return "redirect:/auteurs";
    }
    
    @GetMapping("/livres/{id}")
    public String detailLivre(@PathVariable Long id, Model model) {
        Livre livre = livreService.findById(id);
        if (livre == null) {
            return "redirect:/livres";
        }
        model.addAttribute("livre", livre);
        return "detail-livre";
    }
    
    @GetMapping("/livres/{id}/edit")
    public String editLivreForm(@PathVariable Long id, Model model) {
        Livre livre = livreService.findById(id);
        if (livre == null) {
            return "redirect:/livres";
        }
        model.addAttribute("livre", livre);
        model.addAttribute("auteurs", auteurService.getAllAuteurs());
        return "livre-edit";
    }
    
    @PostMapping("/livres/{id}/edit")
    public String editLivre(@PathVariable Long id, Livre livre, @RequestParam("auteurId") Long auteurId) {
        Livre existingLivre = livreService.findById(id);
        if (existingLivre == null) {
            return "redirect:/livres";
        }
        Auteur auteur = auteurService.findById(auteurId);
        existingLivre.setTitre(livre.getTitre());
        existingLivre.setIsbn(livre.getIsbn());
        existingLivre.setAnneePublication(livre.getAnneePublication());
        existingLivre.setGenre(livre.getGenre());
        existingLivre.setDisponible(livre.isDisponible());
        existingLivre.setAuteur(auteur);
        livreService.save(existingLivre);
        return "redirect:/livres";
    }
    
    @GetMapping("/error")
    public String handleError() {
        return "redirect:/";
    }
}
