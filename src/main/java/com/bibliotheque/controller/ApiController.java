package com.bibliotheque.controller;

import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.AuteurRepository;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Auteur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ApiController {

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private AuteurRepository auteurRepository;

    @GetMapping("/api/stats-direct")
    public Map<String, Object> getStatsDirect() {
        Map<String, Object> stats = new HashMap<>();
        
        // Accès direct à la base
        long totalLivres = livreRepository.count();
        long totalAuteurs = auteurRepository.count();
        long livresDisponibles = livreRepository.countByDisponible(true);
        
        stats.put("totalLivres", totalLivres);
        stats.put("totalAuteurs", totalAuteurs);
        stats.put("livresDisponibles", livresDisponibles);
        stats.put("success", true);
        
        System.out.println("=== STATS DIRECTES ===");
        System.out.println("Total Livres: " + totalLivres);
        System.out.println("Total Auteurs: " + totalAuteurs);
        System.out.println("Livres Disponibles: " + livresDisponibles);
        
        return stats;
    }
    
    @GetMapping("/api/livres")
    public Map<String, Object> getLivres() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Livre> livres = livreRepository.findAll();
            response.put("success", true);
            response.put("data", livres);
            response.put("count", livres.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }
    
    @PostMapping("/api/livres/{id}/reserve")
    public Map<String, Object> reserveBook(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Livre livre = livreRepository.findById(id).orElse(null);
            if (livre != null && livre.isDisponible()) {
                livre.setDisponible(false);
                livreRepository.save(livre);
                response.put("success", true);
                response.put("message", "Livre réservé avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Livre non trouvé ou non disponible");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur lors de la réservation: " + e.getMessage());
        }
        return response;
    }
    
    @PostMapping("/api/livres/{id}/return")
    public Map<String, Object> returnBook(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Livre livre = livreRepository.findById(id).orElse(null);
            if (livre != null) {
                livre.setDisponible(true);
                livreRepository.save(livre);
                response.put("success", true);
                response.put("message", "Livre retourné avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Livre non trouvé");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur lors du retour: " + e.getMessage());
        }
        return response;
    }
    
    @DeleteMapping("/api/auteurs/{id}")
    public Map<String, Object> deleteAuthor(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Vérifier si l'auteur a des livres associés
            List<Livre> livresAuteur = livreRepository.findByAuteurId(id);
            if (!livresAuteur.isEmpty()) {
                response.put("success", false);
                response.put("message", "Impossible de supprimer cet auteur : il a " + livresAuteur.size() + " livre(s) associé(s). Supprimez d'abord les livres.");
            } else if (auteurRepository.existsById(id)) {
                auteurRepository.deleteById(id);
                response.put("success", true);
                response.put("message", "Auteur supprimé avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Auteur non trouvé");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur lors de la suppression: " + e.getMessage());
        }
        return response;
    }
    
    @DeleteMapping("/api/livres/{id}")
    public Map<String, Object> deleteBook(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (livreRepository.existsById(id)) {
                livreRepository.deleteById(id);
                response.put("success", true);
                response.put("message", "Livre supprimé avec succès");
            } else {
                response.put("success", false);
                response.put("message", "Livre non trouvé");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur lors de la suppression: " + e.getMessage());
        }
        return response;
    }
}
