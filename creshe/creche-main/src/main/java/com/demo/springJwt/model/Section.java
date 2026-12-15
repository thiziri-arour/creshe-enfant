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

/** Section par âge (Bébés, Moyens, Grands), affichée sur le site public. */
@Entity
@Table(name = "section")
@Getter
@Setter
@NoArgsConstructor
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "tranche_age")
    private String trancheAge;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "capacite")
    private Integer capacite;

    @Column(name = "ordre")
    private Integer ordre;
}
