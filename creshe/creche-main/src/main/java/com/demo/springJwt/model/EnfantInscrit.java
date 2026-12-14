package com.demo.springJwt.model;

public record EnfantInscrit(Long idEn, String firstName, String lastName) {

    public static EnfantInscrit from(Enfant e) {
        return new EnfantInscrit(e.getIdEn(), e.getFirstName(), e.getLastName());
    }
}
