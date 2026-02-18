package com.demo.springJwt.service;

import com.demo.springJwt.model.InscriptionEvn;
import com.demo.springJwt.model.InscriptionEvnPk;
import com.demo.springJwt.repository.InscriptionEvnRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InscriptionEvnService {

    @Autowired
    private InscriptionEvnRepository inscriptionEvnRepository;

    public InscriptionEvn saveInscription(InscriptionEvn inscription) {
        return inscriptionEvnRepository.save(inscription);
    }

    public List<InscriptionEvn> getAllInscriptions() {
        return inscriptionEvnRepository.findAll();
    }

    public InscriptionEvn getInscriptionById(InscriptionEvnPk id) {
        return inscriptionEvnRepository.findById(id).orElse(null);
    }

    public InscriptionEvn updateInscription(InscriptionEvn inscription) {
        return inscriptionEvnRepository.save(inscription);
    }

    public void deleteInscription(InscriptionEvnPk id) {
        inscriptionEvnRepository.deleteById(id);
    }
}