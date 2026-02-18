package com.demo.springJwt.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Profil;
import com.demo.springJwt.repository.ProfilRepository;

@Service
public class ProfilService {

    
    @Autowired

    public ProfilRepository profilRepository;

    public List<Profil> getAlProfils() {
        return profilRepository.findAll();
    }

    public Optional<Profil> getProfilById(Long idP) {
        return profilRepository.findById(idP);
    }

    public Profil addProfil (Profil profil) {
        return profilRepository.save(profil);
    }

    public void deleteProfil(Long idP) {
        profilRepository.deleteById(idP);
    }

    
}


    

    

