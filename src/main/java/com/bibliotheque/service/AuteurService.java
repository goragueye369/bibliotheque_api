package com.bibliotheque.service;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuteurService {
    
    @Autowired
    private AuteurRepository auteurRepository;

    // Pour StatsService
    public List<Auteur> findAll() {
        return auteurRepository.findAll();
    }
    
    public List<Auteur> getAllAuteurs() {
        return auteurRepository.findAll();
    }
    
    @Transactional
    public Auteur save(Auteur auteur) {
        System.out.println("SERVICE: Sauvegarde de l'auteur " + auteur.getPrenom() + " " + auteur.getNom());
        Auteur saved = auteurRepository.save(auteur);
        System.out.println("SERVICE: Auteur sauvegardé avec ID: " + saved.getId());
        return saved;
    }
    
    public Auteur findById(Long id) {
        return auteurRepository.findById(id).orElse(null);
    }
    
    public Auteur getAuteurById(Long id) {
        return auteurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auteur non trouvé"));
    }
    
    @Transactional
    public Auteur saveAuteur(Auteur auteur) {
        return auteurRepository.save(auteur);
    }
    
    @Transactional
    public Auteur updateAuteur(Long id, Auteur auteurDetails) {
        Auteur auteur = getAuteurById(id);
        auteur.setNom(auteurDetails.getNom());
        auteur.setPrenom(auteurDetails.getPrenom());
        auteur.setNationalite(auteurDetails.getNationalite());
        return auteurRepository.save(auteur);
    }
    
    @Transactional
    public void deleteAuteur(Long id) {
        auteurRepository.deleteById(id);
    }
    
    @Transactional
    public Auteur createAuteur(Auteur auteur) {
        return saveAuteur(auteur);
    }
    
    public List<Auteur> searchAuteurs(String keyword) {
        return auteurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(keyword, keyword);
    }
    
    public List<Auteur> getAuteursByNationalite(String nationalite) {
        return auteurRepository.findByNationaliteContainingIgnoreCase(nationalite);
    }
    
    // Nouvelle méthode pour la page d'accueil
    public long countAll() {
        return auteurRepository.count();
    }
}
