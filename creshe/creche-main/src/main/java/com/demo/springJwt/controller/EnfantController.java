package com.demo.springJwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.demo.springJwt.model.ChildDto;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.EnfantResume;
import com.demo.springJwt.service.EnfantService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/enfants")
@CrossOrigin("http://localhost:3000")
public class EnfantController {

    @Autowired
    private EnfantService enfantService;

    
    @GetMapping("/all")
    public ResponseEntity<List<Enfant>> getAllEnfants() {
        List<Enfant> enfants = enfantService.getAllEnfants();
        return ResponseEntity.ok().body(enfants);
    }

    
    // @GetMapping("/{id}")
    // public ResponseEntity<Enfant> getEnfantById(@PathVariable Long id) {
    //     Optional<Enfant> enfant = enfantService.getEnfantById(id);
    //     return enfant.map(value -> ResponseEntity.ok().body(value))
    //                  .orElseGet(() -> ResponseEntity.notFound().build());
    // }

    /** Enfants d'un parent : le parent lui-même, ou le personnel de la crèche. */
    @GetMapping("/parent/{username}")
    public ResponseEntity<List<EnfantResume>> getEnfantsDuParent(@PathVariable String username,
                                                                Authentication auth) {
        boolean personnel = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("EDUCATEUR") || a.getAuthority().equals("ADMIN"));
        boolean parentConcerne = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("PARENT"))
                && auth.getName().equals(username);
        if (!personnel && !parentConcerne) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(enfantService.getEnfantsDuParent(username));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChildDto> getEnfantById(@PathVariable Long id) {
        Optional<Enfant> enfant = enfantService.getEnfantById(id);
        return enfant.map(value -> {
            ChildDto childDto = enfantService.convertToDto(value);
            return ResponseEntity.ok().body(childDto);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PostMapping("/add")
    public ResponseEntity<Enfant> addEnfant(@RequestBody ChildDto enfant) {

        Enfant newEnfant = enfantService.addEnfant(enfant);
        return ResponseEntity.status(HttpStatus.CREATED).body(newEnfant);
        
    }

   
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteEnfant(@PathVariable Long id) {
        enfantService.deleteEnfant(id);
        return ResponseEntity.noContent().build();
    }

    
}