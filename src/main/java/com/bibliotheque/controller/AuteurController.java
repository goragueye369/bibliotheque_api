package com.bibliotheque.controller;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.service.AuteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auteurs")
public class AuteurController {
    
    @Autowired
    private AuteurService auteurService;
    
    @GetMapping
    public List<Auteur> getAllAuteurs() {
        return auteurService.getAllAuteurs();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Auteur> getAuteurById(@PathVariable Long id) {
        Auteur auteur = auteurService.getAuteurById(id);
        return ResponseEntity.ok(auteur);
    }
    
    @PostMapping
    public ResponseEntity<Auteur> createAuteur(@RequestBody Auteur auteur) {
        Auteur savedAuteur = auteurService.saveAuteur(auteur);  // ← utilisez saveAuteur() !
        return new ResponseEntity<>(savedAuteur, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Auteur> updateAuteur(@PathVariable Long id, @RequestBody Auteur auteur) {
        Auteur updatedAuteur = auteurService.updateAuteur(id, auteur);
        return ResponseEntity.ok(updatedAuteur);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuteur(@PathVariable Long id) {
        auteurService.deleteAuteur(id);
        return ResponseEntity.noContent().build();
    }
}