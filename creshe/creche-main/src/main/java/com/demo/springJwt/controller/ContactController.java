package com.demo.springJwt.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.ContactRequest;
import com.demo.springJwt.model.MessageContact;
import com.demo.springJwt.repository.MessageContactRepository;

/** POST public ; lecture et gestion réservées à ADMIN (voir SecurityConfig). */
@RestController
@RequestMapping("/contact")
public class ContactController {

    private final MessageContactRepository messages;

    public ContactController(MessageContactRepository messages) {
        this.messages = messages;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> envoyer(@RequestBody ContactRequest r) {
        boolean robot = r.siteWeb() != null && !r.siteWeb().isBlank();
        if (!robot) {
            if (vide(r.nom()) || vide(r.email()) || vide(r.message()) || !r.email().contains("@")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Merci d'indiquer votre nom, une adresse e-mail valide et votre message");
            }
            MessageContact m = new MessageContact();
            m.setNom(r.nom().strip());
            m.setEmail(r.email().strip());
            m.setTelephone(r.telephone());
            m.setMessage(r.message().strip());
            m.setRecuLe(LocalDateTime.now());
            messages.save(m);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Message envoyé"));
    }

    @GetMapping
    public List<MessageContact> lister() {
        return messages.findAllByOrderByRecuLeDesc();
    }

    @PutMapping("/{id}/lu")
    public MessageContact marquerLu(@PathVariable Long id) {
        MessageContact m = messages.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message introuvable"));
        m.setLu(true);
        return messages.save(m);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        messages.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }
}
