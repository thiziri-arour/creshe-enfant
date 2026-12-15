package com.demo.springJwt.model;

/** Formulaire de contact public. {@code siteWeb} est un champ piège invisible pour les humains. */
public record ContactRequest(String nom, String email, String telephone, String message, String siteWeb) {
}
