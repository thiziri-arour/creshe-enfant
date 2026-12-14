package com.demo.springJwt.config;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.Enfant;

/** Règles d'accès partagées : le personnel voit tout, un parent seulement ses enfants. */
public final class Acces {

    private Acces() {
    }

    public static boolean aRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }

    public static boolean estPersonnel(Authentication auth) {
        return aRole(auth, "EDUCATEUR") || aRole(auth, "ADMIN");
    }

    public static boolean estParentDe(Authentication auth, Enfant enfant) {
        return aRole(auth, "PARENT") && enfant.getParent() != null
                && auth.getName().equals(enfant.getParent().getUsername());
    }

    /** Lève 403 sauf pour le personnel ou le parent de l'enfant. */
    public static void verifierEnfant(Authentication auth, Enfant enfant) {
        if (!estPersonnel(auth) && !estParentDe(auth, enfant)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
