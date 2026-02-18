package com.demo.springJwt.controller;


import java.util.List;
import java.util.Optional;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Parent;
import com.demo.springJwt.repository.ParentRepository;
import com.demo.springJwt.service.ParentService;





@CrossOrigin( "http://localhost:3000")
@RestController
@RequestMapping("/parents")
public class ParentController {

    @Autowired
    private ParentService parentService;

    @Autowired
    private ParentRepository parentRepository;

    @GetMapping("/all")
    public ResponseEntity<List<Parent>> getAllParents() {
        List<Parent> parents = parentService.getAllParents();
        return ResponseEntity.ok(parents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Parent> getParentById(@PathVariable Long id) {
        return parentService.getParentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/add")
    public ResponseEntity<Parent> addParent(@RequestBody Parent parent) {
        Parent newParent = parentService.addParent(parent);
        return ResponseEntity.status(HttpStatus.SC_CREATED).body(newParent);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteParent(@PathVariable Long id) {
        parentService.deleteParent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/username/{username}")
public ResponseEntity<Long> getIdParentByUsername(@PathVariable String username) {
    Optional<Parent> optionalParent = parentRepository.findByUsername(username);
    if (optionalParent.isPresent()) {
        Parent parent = optionalParent.get();
        Long parentId = parent.getIdU(); 
        return ResponseEntity.ok(parentId);
    } else {
        return ResponseEntity.notFound().build();
    }
}

}