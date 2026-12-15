package com.demo.springJwt.model;

/** Résultat d'une acceptation : le mot de passe provisoire n'est renvoyé qu'une fois, et nul si le compte existait. */
public record AcceptationPreinscription(
        Long parentId,
        String username,
        String motDePasseProvisoire,
        boolean compteExistant,
        Long enfantId) {
}
