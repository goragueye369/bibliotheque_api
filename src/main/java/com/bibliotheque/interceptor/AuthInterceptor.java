package com.bibliotheque.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        
        // Routes publiques qui ne nécessitent pas d'authentification
        if (path.equals("/") || path.equals("/login") || path.equals("/register") || 
            path.startsWith("/css/") || path.startsWith("/js/") || 
            path.startsWith("/images/") || path.startsWith("/webjars/") ||
            path.startsWith("/static/") || path.endsWith(".css") || 
            path.endsWith(".js") || path.endsWith(".png") || 
            path.endsWith(".jpg") || path.endsWith(".ico")) {
            return true;
        }
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si l'utilisateur est connecté
        if (session == null || session.getAttribute("isLoggedIn") == null) {
            response.sendRedirect("/login");
            return false;
        }
        
        return true;
    }
    
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // Ajouter l'utilisateur au modèle si connecté
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("isLoggedIn") != null) {
            if (modelAndView != null) {
                modelAndView.addObject("utilisateur", session.getAttribute("utilisateur"));
            }
        }
    }
}
