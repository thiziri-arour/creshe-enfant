package com.demo.springJwt.model;

/**
 * Corps de POST /pointages : l'enfant est désigné soit par son identifiant,
 * soit par le contenu de son QR code de pointage (ex. "CRECHE-ENFANT-12").
 */
public record PointageRequest(Long enfantId, String qrCode, TypePointage type) {
}
