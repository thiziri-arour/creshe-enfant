package com.demo.springJwt.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.AbsenceDto;
import com.demo.springJwt.model.AbsenceRequest;
import com.demo.springJwt.model.StatutAbsence;
import com.demo.springJwt.service.AbsenceService;

@RestController
@RequestMapping("/absences")
public class AbsenceController {

    private final AbsenceService absenceService;

    public AbsenceController(AbsenceService absenceService) {
        this.absenceService = absenceService;
    }

    /** Parent (pour ses enfants) ou personnel. */
    @PostMapping
    public ResponseEntity<AbsenceDto> declarer(@RequestBody AbsenceRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(absenceService.declarer(request, auth));
    }

    /** Parent (pour ses enfants) ou personnel. */
    @GetMapping("/enfant/{id}")
    public List<AbsenceDto> duEnfant(@PathVariable Long id, Authentication auth) {
        return absenceService.duEnfant(id, auth);
    }

    /** Personnel : absences du jour. */
    @GetMapping("/aujourdhui")
    public List<AbsenceDto> aujourdhui() {
        return absenceService.aujourdhui();
    }

    /** Personnel : absences récentes et à venir. */
    @GetMapping
    public List<AbsenceDto> recentes() {
        return absenceService.recentes();
    }

    /** Personnel : justifier ou non une absence. Corps : {"statut": "JUSTIFIEE"}. */
    @PutMapping("/{id}/statut")
    public AbsenceDto changerStatut(@PathVariable Long id, @RequestBody Map<String, StatutAbsence> corps) {
        return absenceService.changerStatut(id, corps.get("statut"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, Authentication auth) {
        absenceService.supprimer(id, auth);
        return ResponseEntity.noContent().build();
    }
}
