package com.bibliotheque.controller;

import com.bibliotheque.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;
import java.util.HashMap;

@Controller
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/stats")
    public String afficherStats(Model model) {
        try {
            // Calcul des statistiques
            long totalLivres = statsService.getTotalLivres();
            long totalAuteurs = statsService.getTotalAuteurs();
            long livresDisponibles = statsService.getLivresDisponibles();
            String auteurProductif = statsService.getAuteurPlusProductif();
            Map<String, Long> livresParAuteur = statsService.getLivresParAuteur();
            Map<String, Long> livresParGenre = statsService.getStatsParGenre();

            // Ajout des attributs au modèle
            model.addAttribute("totalLivres", totalLivres);
            model.addAttribute("totalAuteurs", totalAuteurs);
            model.addAttribute("livresDisponibles", livresDisponibles);
            model.addAttribute("auteurProductif", auteurProductif);
            model.addAttribute("livresParAuteur", livresParAuteur);
            model.addAttribute("livresParGenre", livresParGenre);

            return "stats";
        } catch (Exception e) {
            // En cas d'erreur, retourner des valeurs par défaut
            model.addAttribute("totalLivres", 0L);
            model.addAttribute("totalAuteurs", 0L);
            model.addAttribute("livresDisponibles", 0L);
            model.addAttribute("auteurProductif", "Aucun auteur");
            model.addAttribute("livresParAuteur", new HashMap<>());
            model.addAttribute("livresParGenre", new HashMap<>());
            model.addAttribute("error", "Erreur lors du chargement des statistiques: " + e.getMessage());
            return "stats";
        }
    }
}
