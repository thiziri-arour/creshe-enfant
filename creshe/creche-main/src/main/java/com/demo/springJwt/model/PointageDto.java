package com.demo.springJwt.model;

import java.time.LocalDateTime;

public record PointageDto(
        Long id,
        Long enfantId,
        String enfantNom,
        TypePointage type,
        LocalDateTime horodatage,
        String pointePar) {

    public static PointageDto from(Pointage p) {
        Enfant e = p.getEnfant();
        return new PointageDto(
                p.getId(),
                e.getIdEn(),
                e.getFirstName() + " " + e.getLastName(),
                p.getType(),
                p.getHorodatage(),
                p.getPointePar());
    }
}
