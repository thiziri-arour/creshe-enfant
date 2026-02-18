package com.demo.springJwt.service;

import com.demo.springJwt.model.Programme_educatif;
import com.demo.springJwt.repository.Programme_educatifRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Programme_educatifService {

    @Autowired
    private Programme_educatifRepository programmeRepository;

    public Programme_educatif saveProgramme(Programme_educatif programme) {
        return programmeRepository.save(programme);
    }

    public List<Programme_educatif> getAllProgrammes() {
        return programmeRepository.findAll();
    }

    public Programme_educatif getProgrammeById(Long id) {
        return programmeRepository.findById(id).orElse(null);
    }

    public Programme_educatif updateProgramme(Programme_educatif programme) {
        return programmeRepository.save(programme);
    }

    public void deleteProgramme(Long id) {
        programmeRepository.deleteById(id);
    }
}