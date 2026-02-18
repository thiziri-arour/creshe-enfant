package com.demo.springJwt.service;

import com.demo.springJwt.model.Educateur;
import com.demo.springJwt.repository.EducateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducateurService {

    @Autowired
    private EducateurRepository educateurRepository;

    public Educateur saveEducateur(Educateur educateur) {
        return educateurRepository.save(educateur);
    }

    public List<Educateur> getAllEducateurs() {
        return educateurRepository.findAll();
    }

    public Educateur getEducateurById(Long id) {
        return educateurRepository.findById(id).orElse(null);
    }

    public Educateur updateEducateur(Educateur educateur) {
        return educateurRepository.save(educateur);
    }

    public void deleteEducateur(Long id) {
        educateurRepository.deleteById(id);
    }
}