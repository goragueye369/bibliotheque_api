package com.bibliotheque.service;

import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UtilisateurService {
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @PostConstruct
    public void init() {
        System.out.println("DEBUG: Initialisation du service utilisateur");
        
        // Forcer la création de l'admin par défaut
        var adminOpt = utilisateurRepository.findByEmail("admin@bibliotheque.com");
        if (!adminOpt.isPresent()) {
            System.out.println("DEBUG: Création de l'admin par défaut");
            Utilisateur admin = new Utilisateur();
            admin.setEmail("admin@bibliotheque.com");
            admin.setMotDePasse("admin123");
            admin.setNom("Admin");
            admin.setPrenom("System");
            admin.setUsername("admin");
            admin.setRole("ADMIN");
            admin.setActif(true);
            admin.setDateInscription(LocalDateTime.now());
            utilisateurRepository.save(admin);
            System.out.println("DEBUG: Admin créé avec succès");
        } else {
            System.out.println("DEBUG: Admin existe déjà");
        }
        
        // Afficher tous les utilisateurs pour déboguer
        var tousLesUtilisateurs = utilisateurRepository.findAll();
        System.out.println("DEBUG: Nombre total d'utilisateurs=" + tousLesUtilisateurs.size());
        for (Utilisateur u : tousLesUtilisateurs) {
            System.out.println("DEBUG: Utilisateur - ID=" + u.getId() + ", email=" + u.getEmail() + ", username=" + u.getUsername());
        }
    }
    
    public Utilisateur inscrire(Utilisateur utilisateur) {
        // Vérifier si l'email ou username existe déjà
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }
        if (utilisateurRepository.existsByUsername(utilisateur.getUsername())) {
            throw new RuntimeException("Ce nom d'utilisateur est déjà utilisé");
        }
        
        // Pour l'instant, on stocke le mot de passe en clair (à améliorer avec BCrypt)
        utilisateur.setDateInscription(LocalDateTime.now());
        utilisateur.setRole("USER");
        utilisateur.setActif(true);
        
        return utilisateurRepository.save(utilisateur);
    }
    
    public Optional<Utilisateur> authentifier(String emailOrUsername, String motDePasse) {
        System.out.println("DEBUG: Tentative authentification - emailOrUsername=" + emailOrUsername);
        
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByEmailOrUsername(emailOrUsername);
        
        if (utilisateurOpt.isPresent()) {
            Utilisateur utilisateur = utilisateurOpt.get();
            System.out.println("DEBUG: Utilisateur trouvé - ID=" + utilisateur.getId() + ", email=" + utilisateur.getEmail());
            
            // Vérification simple du mot de passe (temporaire)
            if (motDePasse.equals(utilisateur.getMotDePasse())) {
                System.out.println("DEBUG: Mot de passe correct - authentification réussie");
                utilisateur.setDerniereConnexion(LocalDateTime.now());
                utilisateurRepository.save(utilisateur);
                return Optional.of(utilisateur);
            } else {
                System.out.println("DEBUG: Mot de passe incorrect");
            }
        } else {
            System.out.println("DEBUG: Utilisateur non trouvé");
        }
        
        return Optional.empty();
    }
    
    public Optional<Utilisateur> findByEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }
    
    public Optional<Utilisateur> findByUsername(String username) {
        return utilisateurRepository.findByUsername(username);
    }
    
    // Méthodes pour l'administration
    public long countAll() {
        return utilisateurRepository.count();
    }
    
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }
    
    public List<Utilisateur> getUtilisateursActifs() {
        return utilisateurRepository.findByActifTrue();
    }
    
    public List<Utilisateur> getAdmins() {
        return utilisateurRepository.findByRole("ADMIN");
    }
    
    public List<Utilisateur> getUsers() {
        return utilisateurRepository.findByRole("USER");
    }
    
    public void desactiverUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        utilisateur.setActif(false);
        utilisateurRepository.save(utilisateur);
    }
    
    public void activerUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        utilisateur.setActif(true);
        utilisateurRepository.save(utilisateur);
    }
    
    public void supprimerUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        // Ne pas supprimer un admin
        if ("ADMIN".equals(utilisateur.getRole())) {
            throw new RuntimeException("Impossible de supprimer un administrateur");
        }
        
        utilisateurRepository.delete(utilisateur);
    }
}
