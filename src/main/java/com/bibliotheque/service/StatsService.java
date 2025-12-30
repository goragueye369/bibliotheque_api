package com.bibliotheque.service;

import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private AuteurRepository auteurRepository;

    public long getTotalLivres() {
        return livreRepository.count();
    }

    public long getTotalAuteurs() {
        return auteurRepository.count();
    }

    public long getLivresDisponibles() {
        return livreRepository.countByDisponible(true);
    }

    public String getAuteurPlusProductif() {
        List<Object[]> results = livreRepository.countLivresParAuteur();
        if (results.isEmpty()) {
            return "Aucun auteur";
        }
        
        Object[] topAuteur = results.get(0);
        String nom = (String) topAuteur[0];
        String prenom = (String) topAuteur[1];
        Long count = (Long) topAuteur[2];
        
        return prenom + " " + nom + " (" + count + " livres)";
    }

    public Map<String, Long> getLivresParAuteur() {
        List<Object[]> results = livreRepository.countLivresParAuteur();
        return results.stream()
                .collect(Collectors.toMap(
                    result -> (String) result[1] + " " + (String) result[0], // prenom + nom
                    result -> (Long) result[2]
                ));
    }
    
    public Map<String, Long> getStatsParGenre() {
        List<Object[]> results = livreRepository.countLivresParGenre();
        return results.stream()
                .collect(Collectors.toMap(
                    result -> (String) result[0], // genre
                    result -> (Long) result[1]  // count
                ));
    }
    
    // Anciennes méthodes gardées pour compatibilité
    public Map<String, Long> getStatsParAuteur() {
        return getLivresParAuteur();
    }
}
