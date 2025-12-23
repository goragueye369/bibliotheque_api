package com.bibliotheque.controller;

import com.bibliotheque.model.Livre;
import com.bibliotheque.service.LivreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/livres")
public class LivreController {
    
    @Autowired
    private LivreService livreService;
    
    @GetMapping
    public List<Livre> getAllLivres() {
        return livreService.getAllLivres();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Livre> getLivreById(@PathVariable Long id) {
        Livre livre = livreService.getLivreById(id);
        return ResponseEntity.ok(livre);
    }
    
    @PostMapping
    public ResponseEntity<Livre> createLivre(@RequestBody Livre livre) {
        Livre savedLivre = livreService.saveLivre(livre);  // ← utilisez saveLivre() !
        return new ResponseEntity<>(savedLivre, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Livre> updateLivre(@PathVariable Long id, @RequestBody Livre livre) {
        Livre updatedLivre = livreService.updateLivre(id, livre);
        return ResponseEntity.ok(updatedLivre);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLivre(@PathVariable Long id) {
        livreService.deleteLivre(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    public List<Livre> searchByTitre(@RequestParam String titre) {
        return livreService.searchByTitre(titre);
    }
    
    @GetMapping("/disponibles")
    public List<Livre> getLivresDisponibles() {
        return livreService.getLivresDisponibles();
    }
}