package com.demo.springJwt.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import com.demo.springJwt.model.InscriptionAct;
import com.demo.springJwt.repository.InscriptionActRepository;

@Service
public class InscriptionActService {
    @Autowired
    private InscriptionActRepository inscriptionActRepository;

    public List<InscriptionAct> getAllInscriptions() {
        return inscriptionActRepository.findAll();
    }



    public InscriptionAct addInscription(InscriptionAct inscription) {
        return inscriptionActRepository.save(inscription);
    }
}
