package com.demo.springJwt.model;

import java.time.LocalDate;

/** Corps de POST /absences. Le statut n'est pris en compte que pour le personnel. */
public record AbsenceRequest(Long enfantId, LocalDate date, String raison, StatutAbsence statut) {
}
