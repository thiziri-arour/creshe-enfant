package com.demo.springJwt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Informations générales de la crèche (une seule ligne, id = 1). */
@Entity
@Table(name = "infos_creche")
@Getter
@Setter
@NoArgsConstructor
public class InfosCreche {

    public static final long ID = 1L;

    @Id
    private Long id = ID;

    private String nom;
    private String slogan;

    @Column(length = 2000)
    private String presentation;

    /** Déroulé d'une journée type, une étape par ligne ("7 h 30 – Accueil des familles"). */
    @Column(name = "journee_type", length = 2000)
    private String journeeType;

    private String adresse;
    private String telephone;
    private String email;

    /** Horaires d'ouverture, en texte libre ("Du dimanche au jeudi, de 7 h 30 à 17 h 30"). */
    private String horaires;

    private Integer capacite;
}
