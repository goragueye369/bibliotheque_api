package com.bibliotheque.service;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuteurService {
    
    @Autowired
    private AuteurRepository auteurRepository;
    
    public List<Auteur> getAllAuteurs() {
        return auteurRepository.findAll();
    }
    
    public Auteur getAuteurById(Long id) {
        return auteurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auteur non trouvé"));
    }
    
    public Auteur saveAuteur(Auteur auteur) {
        return auteurRepository.save(auteur);
    }
    
    public Auteur updateAuteur(Long id, Auteur auteurDetails) {
        Auteur auteur = getAuteurById(id);
        auteur.setNom(auteurDetails.getNom());
        auteur.setPrenom(auteurDetails.getPrenom());
        auteur.setNationalite(auteurDetails.getNationalite());
        return auteurRepository.save(auteur);
    }
    
    public void deleteAuteur(Long id) {
        auteurRepository.deleteById(id);
    }
    
    public Auteur createAuteur(Auteur auteur) {
        return saveAuteur(auteur);
    }
    
    // NOUVELLES méthodes ajoutées
    public List<Auteur> searchAuteurs(String keyword) {
        return auteurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(keyword, keyword);
    }
    
    public List<Auteur> getAuteursByNationalite(String nationalite) {
        return auteurRepository.findByNationaliteContainingIgnoreCase(nationalite);
    }
}