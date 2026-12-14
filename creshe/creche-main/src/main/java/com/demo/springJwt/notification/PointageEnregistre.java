package com.demo.springJwt.notification;

import com.demo.springJwt.model.PointageDto;

/** Événement publié quand un pointage est enregistré. */
public record PointageEnregistre(PointageDto pointage, String parentUsername) {
}
