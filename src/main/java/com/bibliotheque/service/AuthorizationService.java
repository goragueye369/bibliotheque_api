package com.bibliotheque.service;

import com.bibliotheque.model.Utilisateur;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

@Service
public class AuthorizationService {
    
    public boolean isAdmin(HttpSession session) {
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        return utilisateur != null && utilisateur.isAdmin();
    }
    
    public boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("isLoggedIn") != null && 
               (Boolean) session.getAttribute("isLoggedIn");
    }
    
    public Utilisateur getCurrentUser(HttpSession session) {
        return (Utilisateur) session.getAttribute("utilisateur");
    }
    
    public boolean canViewBooks(HttpSession session) {
        return isLoggedIn(session);
    }
    
    public boolean canViewAuthors(HttpSession session) {
        return isLoggedIn(session);
    }
    
    public boolean canAddBooks(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canEditBooks(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canDeleteBooks(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canAddAuthors(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canEditAuthors(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canDeleteAuthors(HttpSession session) {
        return isAdmin(session);
    }
    
    public boolean canReserveBooks(HttpSession session) {
        return isLoggedIn(session);
    }
    
    public boolean canReturnBooks(HttpSession session) {
        return isLoggedIn(session);
    }
}
