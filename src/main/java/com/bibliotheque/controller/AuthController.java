package com.bibliotheque.controller;

import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }
    
    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }
    
    @PostMapping("/register")
    public String register(
            @RequestParam String email,
            @RequestParam String motDePasse,
            @RequestParam String confirmMotDePasse,
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam String username,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        // Validation
        if (email == null || email.trim().isEmpty()) {
            model.addAttribute("error", "L'email est obligatoire");
            return "register";
        }
        
        if (motDePasse == null || motDePasse.length() < 4) {
            model.addAttribute("error", "Le mot de passe doit contenir au moins 4 caractères");
            return "register";
        }
        
        if (!motDePasse.equals(confirmMotDePasse)) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "register";
        }
        
        if (username == null || username.trim().isEmpty()) {
            model.addAttribute("error", "Le nom d'utilisateur est obligatoire");
            return "register";
        }
        
        try {
            Utilisateur utilisateur = new Utilisateur(email, motDePasse, nom, prenom, username);
            utilisateurService.inscrire(utilisateur);
            redirectAttributes.addAttribute("success", "Inscription réussie ! Vous pouvez maintenant vous connecter.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
    
    @PostMapping("/login")
    public String login(
            @RequestParam String emailOrUsername,
            @RequestParam String motDePasse,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        if (emailOrUsername == null || emailOrUsername.trim().isEmpty()) {
            model.addAttribute("error", "L'email ou nom d'utilisateur est obligatoire");
            return "login";
        }
        
        if (motDePasse == null || motDePasse.trim().isEmpty()) {
            model.addAttribute("error", "Le mot de passe est obligatoire");
            return "login";
        }
        
        try {
            var utilisateurOpt = utilisateurService.authentifier(emailOrUsername, motDePasse);
            
            if (utilisateurOpt.isPresent()) {
                Utilisateur utilisateur = utilisateurOpt.get();
                session.setAttribute("utilisateur", utilisateur);
                session.setAttribute("utilisateurId", utilisateur.getId());
                session.setAttribute("isLoggedIn", true);
                redirectAttributes.addAttribute("success", "Bienvenue " + utilisateur.getPrenom() + " !");
                return "redirect:/";
            } else {
                model.addAttribute("error", "Email ou mot de passe incorrect");
                return "login";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la connexion");
            return "login";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addAttribute("info", "Vous avez été déconnecté");
        return "redirect:/login";
    }
}
