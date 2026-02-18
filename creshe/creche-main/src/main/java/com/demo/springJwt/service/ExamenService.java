package com.demo.springJwt.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Examen;
import com.demo.springJwt.repository.ExamenRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ExamenService {

    @Autowired
    private ExamenRepository examenRepository;

    public List<Examen> getAllExamens() {
        return examenRepository.findAll();
    }

    public Optional<Examen> getExamenById(Long id) {
        return examenRepository.findById(id);
    }

    public Examen addExamen(Examen examen) {
        return examenRepository.save(examen);
    }

    public void deleteExamen(Long id) {
        examenRepository.deleteById(id);
    }
}
