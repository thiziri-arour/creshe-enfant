package com.demo.springJwt.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.config.Acces;
import com.demo.springJwt.model.Absence;
import com.demo.springJwt.model.AbsenceDto;
import com.demo.springJwt.model.AbsenceRequest;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.StatutAbsence;
import com.demo.springJwt.repository.AbsenceRepository;
import com.demo.springJwt.repository.EnfantRepository;

@Service
public class AbsenceService {

    private final AbsenceRepository absenceRepository;
    private final EnfantRepository enfantRepository;

    public AbsenceService(AbsenceRepository absenceRepository, EnfantRepository enfantRepository) {
        this.absenceRepository = absenceRepository;
        this.enfantRepository = enfantRepository;
    }

    /**
     * Un parent signale l'absence de son enfant (statut SIGNALEE, date du jour ou à venir) ;
     * le personnel peut saisir n'importe quelle date et choisir le statut.
     */
    @Transactional
    public AbsenceDto declarer(AbsenceRequest req, Authentication auth) {
        if (req.enfantId() == null || req.date() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'enfant et la date sont obligatoires");
        }
        Enfant enfant = enfant(req.enfantId());
        Acces.verifierEnfant(auth, enfant);

        boolean personnel = Acces.estPersonnel(auth);
        if (!personnel && req.date().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une absence ne peut pas être signalée pour une date passée");
        }
        if (absenceRepository.existsByEnfantIdEnAndDate(enfant.getIdEn(), req.date())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une absence est déjà enregistrée pour ce jour");
        }
        StatutAbsence statut = personnel
                ? (req.statut() == null ? StatutAbsence.NON_JUSTIFIEE : req.statut())
                : StatutAbsence.SIGNALEE;

        Absence absence = Absence.builder()
                .enfant(enfant)
                .date(req.date())
                .raison(req.raison() == null ? null : req.raison().strip())
                .statut(statut)
                .signalePar(auth.getName())
                .creeLe(LocalDateTime.now())
                .build();
        return AbsenceDto.from(absenceRepository.save(absence));
    }

    @Transactional(readOnly = true)
    public List<AbsenceDto> duEnfant(Long enfantId, Authentication auth) {
        Acces.verifierEnfant(auth, enfant(enfantId));
        return absenceRepository.findByEnfantIdEnOrderByDateDesc(enfantId).stream().map(AbsenceDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AbsenceDto> aujourdhui() {
        return absenceRepository.findByDate(LocalDate.now()).stream().map(AbsenceDto::from).toList();
    }

    /** Absences du jour et à venir, plus les 30 derniers jours. */
    @Transactional(readOnly = true)
    public List<AbsenceDto> recentes() {
        return absenceRepository.findByDateGreaterThanEqualOrderByDateAsc(LocalDate.now().minusDays(30))
                .stream().map(AbsenceDto::from).toList();
    }

    @Transactional
    public AbsenceDto changerStatut(Long id, StatutAbsence statut) {
        if (statut == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut obligatoire");
        }
        Absence absence = absence(id);
        absence.setStatut(statut);
        return AbsenceDto.from(absence);
    }

    /** Le personnel peut tout supprimer ; un parent seulement ses signalements pas encore traités. */
    @Transactional
    public void supprimer(Long id, Authentication auth) {
        Absence absence = absence(id);
        boolean autorise = Acces.estPersonnel(auth)
                || (Acces.estParentDe(auth, absence.getEnfant()) && absence.getStatut() == StatutAbsence.SIGNALEE);
        if (!autorise) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        absenceRepository.delete(absence);
    }

    public boolean estAbsentAujourdhui(Long enfantId) {
        return absenceRepository.existsByEnfantIdEnAndDate(enfantId, LocalDate.now());
    }

    private Enfant enfant(Long id) {
        return enfantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable"));
    }

    private Absence absence(Long id) {
        return absenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Absence introuvable"));
    }
}
