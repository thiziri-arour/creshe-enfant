
package com.demo.springJwt.service;

import com.demo.springJwt.model.Evenement;
import com.demo.springJwt.repository.EvenementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvenementService {

    @Autowired
    private EvenementRepository evenementRepository;

    public Evenement saveEvenement(Evenement evenement) {
        return evenementRepository.save(evenement);
    }

    public List<Evenement> getAllEvenements() {
        return evenementRepository.findAll();
    }

    public Evenement getEvenementById(Long id) {
        return evenementRepository.findById(id).orElse(null);
    }

    public Evenement updateEvenement(Evenement evenement) {
        // Conserver les inscriptions : le corps de la requête ne les contient pas
        evenementRepository.findById(evenement.getIdE())
                .ifPresent(existant -> evenement.setEnfants(existant.getEnfants()));
        return evenementRepository.save(evenement);
    }

    public void deleteEvenement(Long id) {
        evenementRepository.deleteById(id);
    }
}