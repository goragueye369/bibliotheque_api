package com.bibliotheque.controller;

import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.AuteurService;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Auteur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private LivreService livreService;
    
    @Autowired
    private AuteurService auteurService;
    
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("totalLivres", livreService.countAll());
        model.addAttribute("totalAuteurs", auteurService.countAll());
        model.addAttribute("livresDisponibles", livreService.countByDisponible(true));
        return "index";
    }
    
    @GetMapping("/livres")
    public String livres(Model model) {
        List<Livre> livres = livreService.getAllLivres();
        model.addAttribute("totalLivres", livreService.countAll());
        model.addAttribute("livres", livres);
        return "livres";
    }
    
    @GetMapping("/livres/add")
    public String addLivreForm(Model model) {
        model.addAttribute("livre", new Livre());
        model.addAttribute("auteurs", auteurService.getAllAuteurs());
        return "livre-add";
    }
    
    @PostMapping("/livres/add")
    public String addLivre(Livre livre, @RequestParam("auteurId") Long auteurId) {
        Auteur auteur = auteurService.findById(auteurId);
        livre.setAuteur(auteur);
        livreService.save(livre);
        return "redirect:/livres";
    }
    
    @GetMapping("/auteurs")
    public String auteurs(Model model) {
        List<Auteur> auteurs = auteurService.getAllAuteurs();
        model.addAttribute("totalAuteurs", auteurService.countAll());
        model.addAttribute("auteurs", auteurs);
        return "auteurs";
    }
    
    @GetMapping("/auteurs/add")
    public String addAuteurForm(Model model) {
        model.addAttribute("auteur", new Auteur());
        return "auteur-add";
    }
    
    @PostMapping("/auteurs/add")
    public String addAuteur(Auteur auteur) {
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
