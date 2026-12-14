package com.demo.springJwt.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.config.Acces;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.EnfantInscrit;
import com.demo.springJwt.repository.ActiviteRepository;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.repository.EvenementRepository;

/**
 * Inscription d'un enfant à une activité ou à un événement.
 * Un parent n'inscrit que ses propres enfants ; la liste des inscrits est réservée au personnel.
 */
@RestController
public class InscriptionEnfantController {

    private final ActiviteRepository activiteRepository;
    private final EvenementRepository evenementRepository;
    private final EnfantRepository enfantRepository;

    public InscriptionEnfantController(ActiviteRepository activiteRepository,
                                       EvenementRepository evenementRepository,
                                       EnfantRepository enfantRepository) {
        this.activiteRepository = activiteRepository;
        this.evenementRepository = evenementRepository;
        this.enfantRepository = enfantRepository;
    }

    @GetMapping("/activites/{id}/inscriptions")
    @Transactional(readOnly = true)
    public List<EnfantInscrit> inscritsActivite(@PathVariable Long id, Authentication auth) {
        return liste(activiteRepository.findById(id).orElseThrow(this::introuvable).getEnfants(), auth);
    }

    @PostMapping("/activites/{id}/inscriptions/{enfantId}")
    @Transactional
    public ResponseEntity<Void> inscrireActivite(@PathVariable Long id, @PathVariable Long enfantId, Authentication auth) {
        activiteRepository.findById(id).orElseThrow(this::introuvable).getEnfants().add(enfant(enfantId, auth));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/activites/{id}/inscriptions/{enfantId}")
    @Transactional
    public ResponseEntity<Void> desinscrireActivite(@PathVariable Long id, @PathVariable Long enfantId, Authentication auth) {
        activiteRepository.findById(id).orElseThrow(this::introuvable).getEnfants().remove(enfant(enfantId, auth));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/evenements/{id}/inscriptions")
    @Transactional(readOnly = true)
    public List<EnfantInscrit> inscritsEvenement(@PathVariable Long id, Authentication auth) {
        return liste(evenementRepository.findById(id).orElseThrow(this::introuvable).getEnfants(), auth);
    }

    @PostMapping("/evenements/{id}/inscriptions/{enfantId}")
    @Transactional
    public ResponseEntity<Void> inscrireEvenement(@PathVariable Long id, @PathVariable Long enfantId, Authentication auth) {
        evenementRepository.findById(id).orElseThrow(this::introuvable).getEnfants().add(enfant(enfantId, auth));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/evenements/{id}/inscriptions/{enfantId}")
    @Transactional
    public ResponseEntity<Void> desinscrireEvenement(@PathVariable Long id, @PathVariable Long enfantId, Authentication auth) {
        evenementRepository.findById(id).orElseThrow(this::introuvable).getEnfants().remove(enfant(enfantId, auth));
        return ResponseEntity.noContent().build();
    }

    private List<EnfantInscrit> liste(Set<Enfant> enfants, Authentication auth) {
        if (!Acces.estPersonnel(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return enfants.stream()
                .sorted(Comparator.comparing(Enfant::getFirstName, Comparator.nullsLast(String::compareTo)))
                .map(EnfantInscrit::from)
                .toList();
    }

    private Enfant enfant(Long id, Authentication auth) {
        Enfant enfant = enfantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable"));
        Acces.verifierEnfant(auth, enfant);
        return enfant;
    }

    private ResponseStatusException introuvable() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Activité ou événement introuvable");
    }
}
