package com.demo.springJwt.model;

import java.time.LocalDate;

/** Formulaire public de préinscription. {@code siteWeb} est un champ piège invisible pour les humains. */
public record PreinscriptionRequest(
        String firstName,
        String lastName,
        LocalDate birth,
        String gender,
        Long sectionId,
        String firstNameP,
        String lastNameP,
        String email,
        String telephone,
        String adress,
        String message,
        String siteWeb) {
}
