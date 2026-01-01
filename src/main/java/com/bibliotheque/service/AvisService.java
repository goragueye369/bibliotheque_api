package com.bibliotheque.service;

import com.bibliotheque.model.Avis;
import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.AvisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AvisService {
    
    @Autowired
    private AvisRepository avisRepository;
    
    @Autowired
    private LivreService livreService;
    
    // Créer un avis
    public Avis creerAvis(Long livreId, Long utilisateurId, Integer note, String commentaire) {
        Livre livre = livreService.findById(livreId);
        
        // Vérifier si l'utilisateur a déjà donné un avis pour ce livre
        if (avisRepository.existsByLivreAndUtilisateur(livreId, utilisateurId)) {
            throw new RuntimeException("Vous avez déjà donné un avis pour ce livre");
        }
        
        // Créer l'utilisateur avec l'ID correct
        com.bibliotheque.model.Utilisateur utilisateur = new com.bibliotheque.model.Utilisateur();
        utilisateur.setId(utilisateurId);
        
        Avis avis = new Avis(livre, utilisateur, note);
        avis.setCommentaire(commentaire);
        
        return avisRepository.save(avis);
    }
    
    // Approuver un avis
    public Avis approuverAvis(Long avisId) {
        Avis avis = avisRepository.findById(avisId)
                .orElseThrow(() -> new RuntimeException("Avis non trouvé"));
        
        avis.approuver();
        return avisRepository.save(avis);
    }
    
    // Refuser un avis
    public Avis refuserAvis(Long avisId) {
        Avis avis = avisRepository.findById(avisId)
                .orElseThrow(() -> new RuntimeException("Avis non trouvé"));
        
        avis.refuser();
        return avisRepository.save(avis);
    }
    
    // Supprimer un avis
    public void supprimerAvis(Long avisId) {
        avisRepository.deleteById(avisId);
    }
    
    // Obtenir les avis d'un livre
    public List<Avis> getAvisByLivre(Long livreId) {
        return avisRepository.findByLivreIdOrderByDateAvisDesc(livreId);
    }
    
    // Obtenir les avis approuvés d'un livre
    public List<Avis> getAvisApprouvesByLivre(Long livreId) {
        return avisRepository.findAvisApprouvesByLivre(livreId);
    }
    
    // Obtenir les avis d'un utilisateur
    public List<Avis> getAvisByUtilisateur(Long utilisateurId) {
        return avisRepository.findByUtilisateurIdOrderByDateAvisDesc(utilisateurId);
    }
    
    // Obtenir les avis en attente de validation
    public List<Avis> getAvisEnAttente() {
        return avisRepository.findAvisEnAttente();
    }
    
    // Obtenir la note moyenne d'un livre
    public double getNoteMoyenne(Long livreId) {
        Double moyenne = avisRepository.findNoteMoyenneByLivre(livreId);
        return moyenne != null ? moyenne : 0.0;
    }
    
    // Obtenir le nombre d'avis approuvés pour un livre
    public long getNombreAvisApprouves(Long livreId) {
        return avisRepository.countAvisApprouvesByLivre(livreId);
    }
    
    // Obtenir la distribution des notes pour un livre
    public List<Object[]> getDistributionNotes(Long livreId) {
        return avisRepository.findDistributionNotesByLivre(livreId);
    }
    
    // Obtenir les avis récents
    public List<Avis> getAvisRecents() {
        Pageable pageable = PageRequest.of(0, 10);
        return avisRepository.findAvisRecents(pageable);
    }
    
    // Statistiques
    public long getNombreAvisApprouves() {
        return avisRepository.countAvisApprouves();
    }
    
    public long getNombreAvisEnAttenteValidation() {
        return avisRepository.countAvisEnAttenteValidation();
    }
    
    // Vérifier si un utilisateur peut donner un avis pour un livre
    public boolean peutDonnerAvis(Long livreId, Long utilisateurId) {
        return !avisRepository.existsByLivreAndUtilisateur(livreId, utilisateurId);
    }
    
    // Méthodes pour l'administration
    public List<Avis> getAllAvis() {
        return avisRepository.findAll();
    }
    
    public List<Avis> getAvisApprouves() {
        return avisRepository.findByApprouveTrue();
    }
    
    public List<Avis> getAvisRefuses() {
        return avisRepository.findByApprouveFalse();
    }
    
    public long countAvisApprouves() {
        return avisRepository.countByApprouveTrue();
    }
    
    public long countAvisEnAttenteValidation() {
        return avisRepository.countByApprouveFalse();
    }
}
