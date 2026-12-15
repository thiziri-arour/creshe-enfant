package com.demo.springJwt.controller;

import java.util.List;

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

import com.demo.springJwt.model.InfosCreche;
import com.demo.springJwt.model.MembreEquipe;
import com.demo.springJwt.model.Section;
import com.demo.springJwt.model.ThemeProgramme;
import com.demo.springJwt.repository.InfosCrecheRepository;
import com.demo.springJwt.repository.MembreEquipeRepository;
import com.demo.springJwt.repository.SectionRepository;
import com.demo.springJwt.repository.ThemeProgrammeRepository;

/** Contenus du site public : lecture libre, écriture réservée à ADMIN (voir SecurityConfig). */
@RestController
@RequestMapping("/site")
public class SiteController {

    private final InfosCrecheRepository infos;
    private final SectionRepository sections;
    private final ThemeProgrammeRepository programme;
    private final MembreEquipeRepository equipe;

    public SiteController(InfosCrecheRepository infos, SectionRepository sections,
                          ThemeProgrammeRepository programme, MembreEquipeRepository equipe) {
        this.infos = infos;
        this.sections = sections;
        this.programme = programme;
        this.equipe = equipe;
    }

    @GetMapping("/infos")
    public InfosCreche lireInfos() {
        return infos.findById(InfosCreche.ID).orElseGet(InfosCreche::new);
    }

    @PutMapping("/infos")
    public InfosCreche modifierInfos(@RequestBody InfosCreche corps) {
        corps.setId(InfosCreche.ID);
        return infos.save(corps);
    }

    // --- Sections ---
    @GetMapping("/sections")
    public List<Section> sections() {
        return sections.findAllByOrderByOrdreAscIdAsc();
    }

    @PostMapping("/sections")
    public ResponseEntity<Section> creerSection(@RequestBody Section s) {
        exiger(s.getNom());
        s.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(sections.save(s));
    }

    @PutMapping("/sections/{id}")
    public Section modifierSection(@PathVariable Long id, @RequestBody Section s) {
        trouver(sections.existsById(id));
        exiger(s.getNom());
        s.setId(id);
        return sections.save(s);
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<Void> supprimerSection(@PathVariable Long id) {
        programme.findAll().stream()
                .filter(t -> t.getSection() != null && id.equals(t.getSection().getId()))
                .forEach(t -> {
                    t.setSection(null);
                    programme.save(t);
                });
        sections.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Programme ---
    @GetMapping("/programme")
    public List<ThemeProgramme> programme() {
        return programme.findAllByOrderByOrdreAscIdAsc();
    }

    @PostMapping("/programme")
    public ResponseEntity<ThemeProgramme> creerTheme(@RequestBody ThemeProgramme t) {
        exiger(t.getTitre());
        t.setId(null);
        t.setSection(resoudre(t.getSection()));
        return ResponseEntity.status(HttpStatus.CREATED).body(programme.save(t));
    }

    @PutMapping("/programme/{id}")
    public ThemeProgramme modifierTheme(@PathVariable Long id, @RequestBody ThemeProgramme t) {
        trouver(programme.existsById(id));
        exiger(t.getTitre());
        t.setId(id);
        t.setSection(resoudre(t.getSection()));
        return programme.save(t);
    }

    @DeleteMapping("/programme/{id}")
    public ResponseEntity<Void> supprimerTheme(@PathVariable Long id) {
        programme.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Équipe ---
    @GetMapping("/equipe")
    public List<MembreEquipe> equipe() {
        return equipe.findAllByOrderByOrdreAscIdAsc();
    }

    @PostMapping("/equipe")
    public ResponseEntity<MembreEquipe> creerMembre(@RequestBody MembreEquipe m) {
        exiger(m.getPrenom());
        exiger(m.getRole());
        m.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(equipe.save(m));
    }

    @PutMapping("/equipe/{id}")
    public MembreEquipe modifierMembre(@PathVariable Long id, @RequestBody MembreEquipe m) {
        trouver(equipe.existsById(id));
        exiger(m.getPrenom());
        exiger(m.getRole());
        m.setId(id);
        return equipe.save(m);
    }

    @DeleteMapping("/equipe/{id}")
    public ResponseEntity<Void> supprimerMembre(@PathVariable Long id) {
        equipe.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Section resoudre(Section s) {
        if (s == null || s.getId() == null) {
            return null;
        }
        return sections.findById(s.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Section inconnue"));
    }

    private static void exiger(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Champ obligatoire manquant");
        }
    }

    private static void trouver(boolean existe) {
        if (!existe) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Élément introuvable");
        }
    }
}
