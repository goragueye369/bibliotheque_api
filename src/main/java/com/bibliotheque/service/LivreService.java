package com.bibliotheque.service;

import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Auteur;
import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LivreService {
    
    @Autowired
    private LivreRepository livreRepository;
    
    @Autowired
    private AuteurRepository auteurRepository;
    
    public List<Livre> getAllLivres() {
        return livreRepository.findAll();
    }
    
    public Livre getLivreById(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livre non trouvé"));
    }
    
    public Livre saveLivre(Livre livre) {
        return livreRepository.save(livre);
    }
    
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
    
    public void deleteLivre(Long id) {
        livreRepository.deleteById(id);
    }
    
    public List<Livre> searchByTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCase(titre);
    }
    
    public List<Livre> getLivresDisponibles() {
        return livreRepository.findByDisponibleTrue();
    }
    
    public Livre createLivre(Livre livre) {
        return saveLivre(livre);
    }
    
    // NOUVELLES méthodes ajoutées
    public List<Livre> getLivresByGenre(String genre) {
        return livreRepository.findByGenreContainingIgnoreCase(genre);
    }
    
    public List<Livre> getLivresByAuteur(Long auteurId) {
        return livreRepository.findByAuteurId(auteurId);
    }
    
    // Méthode pour réserver un livre
    public Livre reserverLivre(Long id) {
        Livre livre = getLivreById(id);
        if (!livre.isDisponible()) {
            throw new RuntimeException("Le livre n'est pas disponible");
        }
        livre.setDisponible(false);
        return livreRepository.save(livre);
    }
    
    // Méthode pour retourner un livre
    public Livre retournerLivre(Long id) {
        Livre livre = getLivreById(id);
        livre.setDisponible(true);
        return livreRepository.save(livre);
    }
}