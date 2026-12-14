package com.demo.springJwt.model;

import java.sql.Date;
import java.util.List;

/** Vue d'un enfant pour l'espace parent, avec son statut de présence du jour. */
public record EnfantResume(
        Long idEn,
        String firstName,
        String lastName,
        Date birth,
        String gender,
        String statut,
        List<Long> activiteIds,
        List<Long> evenementIds) {
}
