package com.demo.springJwt.controller;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Profil;
import com.demo.springJwt.service.ProfilService;



@RestController
@RequestMapping("/profils")
@CrossOrigin("http://localhost:3000")
public class ProfilController {

    @Autowired
    private ProfilService profilService;

    @GetMapping("/all")
    public List<Profil> getAllProfils() {
        return profilService.getAlProfils();
    }

    @GetMapping("/{idP}")
    public Optional<Profil> getProfilById(@PathVariable Long idP) {
        return profilService.getProfilById(idP);
    }

    @PostMapping("/add")
    public Profil addProfil(@RequestBody Profil profil) {
        return profilService.addProfil(profil);
    }

    @DeleteMapping("/delete/{idP}")
    public void deleteProfil(@PathVariable Long idP) {
        profilService.deleteProfil(idP);
    }
}
