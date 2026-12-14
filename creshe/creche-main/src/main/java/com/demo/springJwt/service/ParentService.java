package com.demo.springJwt.service;



import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Parent;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.repository.ParentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ParentService {

    @Autowired
    private ParentRepository parentRepository;

    public List<Parent> getAllParents() {
        return parentRepository.findAll();
    }

    public Optional<Parent> getParentById(Long id) {
        return parentRepository.findById(id);
    }

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    public Parent addParent(Parent parent) {
        if (parent.getUsername() == null || parent.getUsername().isBlank()
                || parent.getPassword() == null || parent.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom d'utilisateur et mot de passe obligatoires");
        }
        if (userRepository.existsByUsername(parent.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur existe déjà");
        }
        parent.setIdU(null);
        parent.setPassword(passwordEncoder.encode(parent.getPassword()));
        parent.setRole(Role.PARENT);
        if (parent.getEnfant() == null) {
            parent.setEnfant(new ArrayList<>());
        }
        return parentRepository.save(parent);
    }

    public void deleteParent(Long id) {
        parentRepository.deleteById(id);
    }


    public Optional<Parent> getParentByUsername(String username) {
        return parentRepository.findByUsername(username);
    }
    
}
