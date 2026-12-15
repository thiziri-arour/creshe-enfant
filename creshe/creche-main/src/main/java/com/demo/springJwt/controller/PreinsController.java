package com.demo.springJwt.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.AcceptationPreinscription;
import com.demo.springJwt.model.Preins;
import com.demo.springJwt.model.PreinscriptionRequest;
import com.demo.springJwt.service.PreinsService;

@RestController
@RequestMapping("/preins")
public class PreinsController {

    private final PreinsService preinsService;

    public PreinsController(PreinsService preinsService) {
        this.preinsService = preinsService;
    }

    /** Public : dépôt d'une demande depuis le site. */
    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> deposer(@RequestBody PreinscriptionRequest request) {
        preinsService.deposer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Demande reçue"));
    }

    /** ADMIN (voir SecurityConfig). */
    @GetMapping("/Allpreins")
    public List<Preins> toutes() {
        return preinsService.toutes();
    }

    @PostMapping("/{id}/accepter")
    public AcceptationPreinscription accepter(@PathVariable Long id) {
        return preinsService.accepter(id);
    }

    @PostMapping("/{id}/refuser")
    public Preins refuser(@PathVariable Long id) {
        return preinsService.refuser(id);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        preinsService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
