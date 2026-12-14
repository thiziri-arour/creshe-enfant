package com.demo.springJwt.service;

import com.demo.springJwt.model.Educateur;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.repository.EducateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducateurService {

    @Autowired
    private EducateurRepository educateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    public Educateur saveEducateur(Educateur educateur) {
        if (educateur.getUsername() == null || educateur.getUsername().isBlank()
                || educateur.getPassword() == null || educateur.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom d'utilisateur et mot de passe obligatoires");
        }
        if (userRepository.existsByUsername(educateur.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur existe déjà");
        }
        educateur.setIdU(null);
        educateur.setPassword(passwordEncoder.encode(educateur.getPassword()));
        educateur.setRole(Role.EDUCATEUR);
        return educateurRepository.save(educateur);
    }

    public List<Educateur> getAllEducateurs() {
        return educateurRepository.findAll();
    }

    public Educateur getEducateurById(Long id) {
        return educateurRepository.findById(id).orElse(null);
    }

    public Educateur updateEducateur(Educateur educateur) {
        Educateur existant = educateurRepository.findById(educateur.getIdU()).orElseThrow();
        if (educateur.getPassword() == null || educateur.getPassword().isBlank()) {
            educateur.setPassword(existant.getPassword());
        } else {
            educateur.setPassword(passwordEncoder.encode(educateur.getPassword()));
        }
        educateur.setRole(Role.EDUCATEUR);
        return educateurRepository.save(educateur);
    }

    public void deleteEducateur(Long id) {
        educateurRepository.deleteById(id);
    }
}