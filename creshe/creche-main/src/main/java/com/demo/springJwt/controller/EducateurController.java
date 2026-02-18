package com.demo.springJwt.controller;

import com.demo.springJwt.model.Educateur;
import com.demo.springJwt.service.EducateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/educateurs")
public class EducateurController {

    @Autowired
    private EducateurService educateurService;

    @PostMapping
    public ResponseEntity<Educateur> saveEducateur(@RequestBody Educateur educateur) {
        return new ResponseEntity<>(educateurService.saveEducateur(educateur), HttpStatus.CREATED);
    }

    @GetMapping
    public List<Educateur> getAllEducateurs() {
        return educateurService.getAllEducateurs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Educateur> getEducateurById(@PathVariable Long id) {
        Educateur educateur = educateurService.getEducateurById(id);
        return ResponseEntity.ok(educateur);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Educateur> updateEducateur(@PathVariable Long id, @RequestBody Educateur educateur) {
        educateur.setIdU(id);
        Educateur updatedEducateur = educateurService.updateEducateur(educateur);
        return ResponseEntity.ok(updatedEducateur);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEducateur(@PathVariable Long id) {
        educateurService.deleteEducateur(id);
        return new ResponseEntity<>("Educateur deleted successfully", HttpStatus.OK);
    }
}