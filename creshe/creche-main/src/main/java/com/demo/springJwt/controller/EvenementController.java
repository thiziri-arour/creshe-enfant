package com.demo.springJwt.controller;

import com.demo.springJwt.model.Evenement;
import com.demo.springJwt.service.EvenementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evenements")
public class EvenementController {

    @Autowired
    private EvenementService evenementService;

    @PostMapping
    public ResponseEntity<Evenement> saveEvenement(@RequestBody Evenement evenement) {
        return new ResponseEntity<>(evenementService.saveEvenement(evenement), HttpStatus.CREATED);
    }

    @GetMapping
    public List<Evenement> getAllEvenements() {
        return evenementService.getAllEvenements();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Evenement> getEvenementById(@PathVariable Long id) {
        Evenement evenement = evenementService.getEvenementById(id);
        return ResponseEntity.ok(evenement);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Evenement> updateEvenement(@PathVariable Long id, @RequestBody Evenement evenement) {
        evenement.setIdE(id);
        Evenement updatedEvenement = evenementService.updateEvenement(evenement);
        return ResponseEntity.ok(updatedEvenement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEvenement(@PathVariable Long id) {
        evenementService.deleteEvenement(id);
        return new ResponseEntity<>("Evenement deleted successfully", HttpStatus.OK);
    }
}