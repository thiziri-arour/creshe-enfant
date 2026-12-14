package com.demo.springJwt.service;



import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Parent;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.repository.ParentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    public Parent addParent(Parent parent) {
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
