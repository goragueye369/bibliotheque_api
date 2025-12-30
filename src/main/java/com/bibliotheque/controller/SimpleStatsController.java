package com.bibliotheque.controller;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.AuteurRepository;
import com.bibliotheque.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SimpleStatsController {

    @Autowired
    private AuteurRepository auteurRepository;
    
    @Autowired
    private LivreRepository livreRepository;

    @GetMapping("/stats-simple")
    public String stats(Model model) {
        // Récupérer les vraies données de la base
        long totalLivres = livreRepository.count();
        long totalAuteurs = auteurRepository.count();
        long livresDisponibles = livreRepository.countByDisponible(true);
        
        System.out.println("=== STATS PAGE ===");
        System.out.println("Total Livres: " + totalLivres);
        System.out.println("Total Auteurs: " + totalAuteurs);
        System.out.println("Livres Disponibles: " + livresDisponibles);
        
        // Ajouter au modèle
        model.addAttribute("totalLivres", totalLivres);
        model.addAttribute("totalAuteurs", totalAuteurs);
        model.addAttribute("livresDisponibles", livresDisponibles);
        
        return "stats";
    }
    
    @GetMapping("/livres-simple")
    public String livres(Model model) {
        List<Livre> livres = livreRepository.findAll();
        model.addAttribute("livres", livres);
        model.addAttribute("totalLivres", livreRepository.count());
        
        System.out.println("=== LIVRES PAGE ===");
        System.out.println("Nombre de livres: " + livres.size());
        
        return "livres";
    }
    
    @GetMapping("/auteurs-simple")
    public String auteurs(Model model) {
        List<Auteur> auteurs = auteurRepository.findAll();
        model.addAttribute("auteurs", auteurs);
        model.addAttribute("totalAuteurs", auteurRepository.count());
        
        System.out.println("=== AUTEURS PAGE ===");
        System.out.println("Nombre d'auteurs: " + auteurs.size());
        
        return "auteurs";
    }
    
    @GetMapping("/livres/add-simple")
    public String addLivreForm(Model model) {
        model.addAttribute("livre", new Livre());
        model.addAttribute("auteurs", auteurRepository.findAll());
        return "livre-add";
    }
    
    @PostMapping("/livres/add-simple")
    public String addLivre(Livre livre, @RequestParam("auteurId") Long auteurId) {
        System.out.println("=== AJOUT LIVRE ===");
        System.out.println("Titre: " + livre.getTitre());
        System.out.println("Auteur ID: " + auteurId);
        
        Auteur auteur = auteurRepository.findById(auteurId).orElse(null);
        if (auteur != null) {
            livre.setAuteur(auteur);
            Livre saved = livreRepository.save(livre);
            System.out.println("Livre sauvegardé avec ID: " + saved.getId());
            System.out.println("Total livres après ajout: " + livreRepository.count());
        }
        
        return "redirect:/livres-simple";
    }
    
    @GetMapping("/auteurs/add-simple")
    public String addAuteurForm(Model model) {
        model.addAttribute("auteur", new Auteur());
        return "auteur-add";
    }
    
    @PostMapping("/auteurs/add-simple")
    public String addAuteur(Auteur auteur) {
        System.out.println("=== AJOUT AUTEUR ===");
        System.out.println("Nom: " + auteur.getNom());
        System.out.println("Prénom: " + auteur.getPrenom());
        
        Auteur saved = auteurRepository.save(auteur);
        System.out.println("Auteur sauvegardé avec ID: " + saved.getId());
        System.out.println("Total auteurs après ajout: " + auteurRepository.count());
        
        return "redirect:/auteurs-simple";
    }
}
