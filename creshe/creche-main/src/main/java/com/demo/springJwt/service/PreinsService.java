package com.demo.springJwt.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.AcceptationPreinscription;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.Parent;
import com.demo.springJwt.model.Preins;
import com.demo.springJwt.model.PreinscriptionRequest;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.model.StatutPreinscription;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.repository.ParentRepository;
import com.demo.springJwt.repository.PreinsRepository;
import com.demo.springJwt.repository.UserRepository;

@Service
public class PreinsService {

    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PreinsRepository preinsRepository;
    private final ParentRepository parentRepository;
    private final EnfantRepository enfantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PreinsService(PreinsRepository preinsRepository, ParentRepository parentRepository,
                         EnfantRepository enfantRepository, UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.preinsRepository = preinsRepository;
        this.parentRepository = parentRepository;
        this.enfantRepository = enfantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Enregistre une demande ; renvoie vide (sans erreur) si le champ piège est rempli. */
    public Optional<Preins> deposer(PreinscriptionRequest r) {
        if (r.siteWeb() != null && !r.siteWeb().isBlank()) {
            return Optional.empty();
        }
        if (vide(r.firstName()) || vide(r.lastName()) || r.birth() == null || vide(r.firstNameP())
                || vide(r.lastNameP()) || vide(r.email()) || vide(r.telephone())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Merci de remplir les champs obligatoires : enfant, date de naissance, parent, e-mail et téléphone");
        }
        if (!r.email().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adresse e-mail invalide");
        }
        Preins p = new Preins();
        p.setFirstName(r.firstName().strip());
        p.setLastName(r.lastName().strip());
        p.setBirth(r.birth());
        p.setGender(r.gender());
        p.setSectionId(r.sectionId());
        p.setFirstNameP(r.firstNameP().strip());
        p.setLastNameP(r.lastNameP().strip());
        p.setEmail(r.email().strip().toLowerCase());
        p.setTelephone(r.telephone().strip());
        p.setAdress(r.adress());
        p.setMessage(r.message());
        p.setStatut(StatutPreinscription.EN_ATTENTE);
        p.setDemandeLe(LocalDateTime.now());
        return Optional.of(preinsRepository.save(p));
    }

    public List<Preins> toutes() {
        return preinsRepository.findAll().stream()
                .sorted((a, b) -> b.getIdU().compareTo(a.getIdU()))
                .toList();
    }

    /** Crée (ou retrouve par e-mail) le parent, crée l'enfant et passe la demande à ACCEPTEE. */
    @Transactional
    public AcceptationPreinscription accepter(Long id) {
        Preins p = enAttente(id);
        // Rattachement à un compte existant seulement si l'e-mail ET le nom du parent correspondent :
        // un e-mail seul (non vérifié) ne suffit pas à lier un enfant au compte de quelqu'un d'autre.
        // Même e-mail mais autre nom : on bloque pour vérification plutôt que de créer un doublon.
        Optional<Parent> existant = parentRepository.findByEmail(p.getEmail());
        if (existant.isPresent()
                && !(memeNom(existant.get().getFirstName(), p.getFirstNameP())
                        && memeNom(existant.get().getLastName(), p.getLastNameP()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un compte parent utilise déjà cet e-mail sous un autre nom : vérifiez la demande avec la famille");
        }
        Parent parent;
        String motDePasse = null;
        if (existant.isPresent()) {
            parent = existant.get();
        } else {
            motDePasse = motDePasseProvisoire();
            parent = new Parent();
            parent.setFirstName(p.getFirstNameP());
            parent.setLastName(p.getLastNameP());
            parent.setEmail(p.getEmail());
            parent.setAdress(p.getAdress());
            parent.setUsername(usernameLibre(p.getEmail()));
            parent.setPassword(passwordEncoder.encode(motDePasse));
            parent.setRole(Role.PARENT);
            parent.setEnfant(new ArrayList<>());
            parent = parentRepository.save(parent);
        }
        Enfant enfant = Enfant.builder()
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .birth(java.sql.Date.valueOf(p.getBirth()))
                .gender(p.getGender())
                .parent(parent)
                .build();
        enfant = enfantRepository.save(enfant);
        p.setStatut(StatutPreinscription.ACCEPTEE);
        preinsRepository.save(p);
        return new AcceptationPreinscription(parent.getIdU(), parent.getUsername(), motDePasse,
                existant.isPresent(), enfant.getIdEn());
    }

    @Transactional
    public Preins refuser(Long id) {
        Preins p = enAttente(id);
        p.setStatut(StatutPreinscription.REFUSEE);
        return preinsRepository.save(p);
    }

    public void supprimer(Long id) {
        if (!preinsRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Préinscription introuvable");
        }
        preinsRepository.deleteById(id);
    }

    String usernameLibre(String email) {
        String base = email.substring(0, email.indexOf('@')).toLowerCase().replaceAll("[^a-z0-9._-]", "");
        if (base.isEmpty()) {
            base = "parent";
        }
        String candidat = base;
        for (int i = 2; userRepository.existsByUsername(candidat); i++) {
            candidat = base + i;
        }
        return candidat;
    }

    private Preins enAttente(Long id) {
        Preins p = preinsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Préinscription introuvable"));
        if (p.getStatut() != StatutPreinscription.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà été traitée");
        }
        return p;
    }

    private static String motDePasseProvisoire() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private static boolean memeNom(String a, String b) {
        return a != null && b != null && a.strip().equalsIgnoreCase(b.strip());
    }

    private static boolean vide(String s) {
        return s == null || s.isBlank();
    }
}
