package com.demo.springJwt.controller;

import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.Evenement;
import com.demo.springJwt.model.InscriptionEvn;
import com.demo.springJwt.model.InscriptionEvnPk;
import com.demo.springJwt.service.InscriptionEvnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inscriptionsE")
public class InscriptionEvnController {

    @Autowired
    private InscriptionEvnService inscriptionEvnService;

    @PostMapping
    public ResponseEntity<InscriptionEvn> saveInscription(@RequestBody InscriptionEvn inscription) {
        return new ResponseEntity<>(inscriptionEvnService.saveInscription(inscription), HttpStatus.CREATED);
    }

    @GetMapping
    public List<InscriptionEvn> getAllInscriptions() {
        return inscriptionEvnService.getAllInscriptions();
    }

    @GetMapping("/{enfantId}/{evenementId}")
    public ResponseEntity<InscriptionEvn> getInscriptionById(@PathVariable Long enfantId, @PathVariable Long evenementId) {
        InscriptionEvnPk id = new InscriptionEvnPk(enfantId, evenementId);
        InscriptionEvn inscription = inscriptionEvnService.getInscriptionById(id);
        return ResponseEntity.ok(inscription);
    }

    // @PutMapping("/{enfantId}/{evenementId}")
    // public ResponseEntity<InscriptionEvn> updateInscription(@PathVariable Long enfantId, @PathVariable Long evenementId, @RequestBody InscriptionEvn inscription) {
    //     InscriptionEvnPk id = new InscriptionEvnPk(enfantId, evenementId);
    //     inscription.setEnfant(new Enfant(enfantId));
    //     inscription.setEvenement(new Evenement(evenementId));
    //     InscriptionEvn updatedInscription = inscriptionEvnService.updateInscription(inscription);
    //     return ResponseEntity.ok(updatedInscription);
    // }

    @DeleteMapping("/{enfantId}/{evenementId}")
    public ResponseEntity<String> deleteInscription(@PathVariable Long enfantId, @PathVariable Long evenementId) {
        InscriptionEvnPk id = new InscriptionEvnPk(enfantId, evenementId);
        inscriptionEvnService.deleteInscription(id);
        return new ResponseEntity<>("Inscription deleted successfully", HttpStatus.OK);
    }
}