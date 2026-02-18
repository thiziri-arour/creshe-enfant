package com.demo.springJwt.service;



import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Activite;
import com.demo.springJwt.repository.ActiviteRepository;



@Service
public class ActiviteService {


    
    @Autowired
    private ActiviteRepository activiteRepository;

    public List<Activite> getAllActivites() {
        return activiteRepository.findAll();
    }

    public Optional<Activite> getActiviteById(Long id) {
        return activiteRepository.findById(id);
    }

    public Activite addActivite(Activite activite) {
        return activiteRepository.save(activite);
    }

    public void deleteActivite(Long idA) {
        activiteRepository.deleteById(idA);
    }

    
}


    

