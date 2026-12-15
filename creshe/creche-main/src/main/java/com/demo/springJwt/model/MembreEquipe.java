package com.demo.springJwt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Profil public d'un membre de l'équipe (distinct des comptes de connexion). */
@Entity
@Table(name = "membre_equipe")
@Getter
@Setter
@NoArgsConstructor
public class MembreEquipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String prenom;

    private String nom;

    @Column(nullable = false)
    private String role;

    @Column(length = 1000)
    private String bio;

    private String photoUrl;

    private Integer ordre;
}
