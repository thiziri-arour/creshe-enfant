package com.demo.springJwt.controller;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Activite;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.InscriptionAct;
import com.demo.springJwt.model.InscriptionDTO;
import com.demo.springJwt.service.ActiviteService;
import com.demo.springJwt.service.EnfantService;
import com.demo.springJwt.service.InscriptionActService;


@RestController
@RequestMapping("/activites")
public class ActiviteController {

    @Autowired
    private ActiviteService activiteService;
    @Autowired
    private InscriptionActService inscriptionActService;
    @Autowired
    private EnfantService enfantService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<Activite> getAllActivites() {
        return activiteService.getAllActivites();
    }

    
    @GetMapping("/{id}")
    public Optional<Activite> getActiviteById(@PathVariable Long id) {
        return activiteService.getActiviteById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public Activite addActivite(@RequestBody Activite activite) {
        return activiteService.addActivite(activite);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public void deleteActivite(@PathVariable Long id) {
        activiteService.deleteActivite(id);
    }

    // @PostMapping("/{idEn}/{idA}")
    // public void creerInscription(@PathVariable Long idEn,@PathVariable Long idA,@RequestBody InscriptionDTO inscriptionDTO) {
    //   Enfant enfant = enfantService.getEnfantById(idEn).get();
    //   Activite activite = activiteService.getActiviteById(idA).get();

    //     InscriptionAct inscriptionAct = new InscriptionAct();
    //     inscriptionAct.setEnfant(enfant);
    //     inscriptionAct.setActivite(activite);
    //     inscriptionAct.setDate(inscriptionDTO.getDate());
    //     inscriptionAct.setIspay(inscriptionDTO.isPay());

      
    //     inscriptionActService.addInscription(inscriptionAct);
        
    // }
    
}

