package com.bibliotheque.service;

import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Auteur;
import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LivreService {
    
    @Autowired
    private LivreRepository livreRepository;
    
    @Autowired
    private AuteurRepository auteurRepository;

    // Pour StatsService
    public List<Livre> findAll() {
        return livreRepository.findAll();
    }
    
    public List<Livre> getAllLivres() {
        return livreRepository.findAll();
    }
    
    public Livre findById(Long id) {
        return livreRepository.findById(id).orElse(null);
    }
    
    @Transactional
    public Livre save(Livre livre) {
        System.out.println("SERVICE: Sauvegarde du livre " + livre.getTitre());
        Livre saved = livreRepository.save(livre);
        System.out.println("SERVICE: Livre sauvegardé avec ID: " + saved.getId());
        return saved;
    }
    
    public Livre getLivreById(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livre non trouvé"));
    }
    
    @Transactional
    public Livre saveLivre(Livre livre) {
        return livreRepository.save(livre);
    }
    
    @Transactional
    public Livre updateLivre(Long id, Livre livreDetails) {
        Livre livre = getLivreById(id);
        
        livre.setTitre(livreDetails.getTitre());
        livre.setIsbn(livreDetails.getIsbn());
        livre.setAnneePublication(livreDetails.getAnneePublication());
        livre.setGenre(livreDetails.getGenre());
        livre.setDisponible(livreDetails.isDisponible());
        
        if (livreDetails.getAuteur() != null && livreDetails.getAuteur().getId() != null) {
            Auteur auteur = auteurRepository.findById(livreDetails.getAuteur().getId())
                    .orElseThrow(() -> new RuntimeException("Auteur non trouvé"));
            livre.setAuteur(auteur);
        }
        
        return livreRepository.save(livre);
    }
    
    @Transactional
    public void deleteLivre(Long id) {
        livreRepository.deleteById(id);
    }
    
    public List<Livre> searchByTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCase(titre);
    }
    
    public List<Livre> getLivresDisponibles() {
        return livreRepository.findByDisponibleTrue();
    }
    
    @Transactional
    public Livre createLivre(Livre livre) {
        return saveLivre(livre);
    }
    
    public List<Livre> getLivresByGenre(String genre) {
        return livreRepository.findByGenreContainingIgnoreCase(genre);
    }
    
    public List<Livre> getLivresByAuteur(Long auteurId) {
        return livreRepository.findByAuteurId(auteurId);
    }
    
    @Transactional
    public Livre reserverLivre(Long id) {
        Livre livre = getLivreById(id);
        if (!livre.isDisponible()) {
            throw new RuntimeException("Le livre n'est pas disponible");
        }
        livre.setDisponible(false);
        return livreRepository.save(livre);
    }
    
    @Transactional
    public Livre retournerLivre(Long id) {
        Livre livre = getLivreById(id);
        livre.setDisponible(true);
        return livreRepository.save(livre);
    }
    
    // Nouvelles méthodes pour la page d'accueil
    public long countAll() {
        return livreRepository.count();
    }
    
    public long countByDisponible(boolean disponible) {
        return livreRepository.countByDisponible(disponible);
    }
    
    public List<Livre> findRecentBooks(int limit) {
        return livreRepository.findTop10ByOrderByAnneePublicationDesc();
    }
    
    public List<Livre> searchBooks(String query) {
        return livreRepository.searchBooks(query);
    }
}
