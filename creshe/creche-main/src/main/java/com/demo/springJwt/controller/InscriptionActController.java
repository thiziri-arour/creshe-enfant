package com.demo.springJwt.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.demo.springJwt.model.InscriptionAct;
import com.demo.springJwt.service.InscriptionActService;

import java.util.List;

@RestController
@RequestMapping("/inscriptionsA")
public class InscriptionActController {

    @Autowired
    private InscriptionActService inscriptionActService;

    @GetMapping("/all")
    public ResponseEntity<List<InscriptionAct>> getAllInscriptions() {
        List<InscriptionAct> inscriptions = inscriptionActService.getAllInscriptions();
        return ResponseEntity.ok(inscriptions);
    }



    @PostMapping("/add")
    public ResponseEntity<InscriptionAct> addInscription(@RequestBody InscriptionAct inscription) {
        InscriptionAct newInscription = inscriptionActService.addInscription(inscription);
        return ResponseEntity.status(HttpStatus.CREATED).body(newInscription);
    }


}