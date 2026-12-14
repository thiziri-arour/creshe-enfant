package com.demo.springJwt.model;

import java.time.LocalDate;

public record AbsenceDto(
        Long id,
        Long enfantId,
        String enfantNom,
        LocalDate date,
        String raison,
        StatutAbsence statut,
        String signalePar) {

    public static AbsenceDto from(Absence a) {
        Enfant e = a.getEnfant();
        return new AbsenceDto(a.getIdAb(), e.getIdEn(), e.getFirstName() + " " + e.getLastName(),
                a.getDate(), a.getRaison(), a.getStatut(), a.getSignalePar());
    }
}
