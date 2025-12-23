package com.bibliotheque.controller;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.model.Livre;
import com.bibliotheque.service.AuteurService;
import com.bibliotheque.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class WebController {
    
    @Autowired
    private LivreService livreService;
    
    @Autowired
    private AuteurService auteurService;
    
    // Page d'accueil
    @GetMapping("/")
    public String home(Model model) {
        List<Livre> livres = livreService.getAllLivres();
        List<Auteur> auteurs = auteurService.getAllAuteurs();
        
        long totalLivres = livres.size();
        long totalAuteurs = auteurs.size();
        long livresDisponibles = livreService.getLivresDisponibles().size();
        
        model.addAttribute("totalLivres", totalLivres);
        model.addAttribute("totalAuteurs", totalAuteurs);
        model.addAttribute("livresDisponibles", livresDisponibles);
        model.addAttribute("message", "Bienvenue à la Bibliothèque");
        
        return "index";
    }
    
    // Liste des livres
    @GetMapping("/livres")
    public String listeLivres(
            @RequestParam(required = false) String search,
            Model model) {
        
        List<Livre> livres;
        
        if (search != null && !search.isEmpty()) {
            livres = livreService.searchByTitre(search);
            model.addAttribute("searchTerm", search);
        } else {
            livres = livreService.getAllLivres();
        }
        
        model.addAttribute("livres", livres);
        model.addAttribute("total", livres.size());
        
        return "livres";
    }
    
    // Détail d'un livre
    @GetMapping("/livres/{id}")
    public String detailLivre(@PathVariable Long id, Model model) {
        Livre livre = livreService.getLivreById(id);
        model.addAttribute("livre", livre);
        return "detail-livre";
    }
    
    // Liste des auteurs
    @GetMapping("/auteurs")
    public String listeAuteurs(
            @RequestParam(required = false) String search,
            Model model) {
        
        List<Auteur> auteurs;
        
        if (search != null && !search.isEmpty()) {
            auteurs = auteurService.searchAuteurs(search);
            model.addAttribute("searchTerm", search);
        } else {
            auteurs = auteurService.getAllAuteurs();
        }
        
        model.addAttribute("auteurs", auteurs);
        
        return "auteurs";
    }
    
    // Détail d'un auteur
    @GetMapping("/auteurs/{id}")
    public String detailAuteur(@PathVariable Long id, Model model) {
        Auteur auteur = auteurService.getAuteurById(id);
        model.addAttribute("auteur", auteur);
        return "detail-auteur";
    }
    
    // Page de statistiques
    @GetMapping("/stats")
    public String stats(Model model) {
        List<Livre> livres = livreService.getAllLivres();
        List<Auteur> auteurs = auteurService.getAllAuteurs();
        
        long totalLivres = livres.size();
        long livresDisponibles = livreService.getLivresDisponibles().size();
        long totalAuteurs = auteurs.size();
        
        model.addAttribute("totalLivres", totalLivres);
        model.addAttribute("livresDisponibles", livresDisponibles);
        model.addAttribute("totalAuteurs", totalAuteurs);
        
        return "stats";
    }
}