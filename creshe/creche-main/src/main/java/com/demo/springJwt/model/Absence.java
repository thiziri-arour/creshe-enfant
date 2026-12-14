package com.demo.springJwt.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Absence d'un enfant pour une journée, signalée par un parent ou saisie par la crèche. */
@Entity
@Table(name = "absence")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Absence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idAb;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enfant_id")
    private Enfant enfant;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "raison", length = 500)
    private String raison;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutAbsence statut;

    /** Nom d'utilisateur de la personne qui a déclaré l'absence. */
    @Column(name = "signale_par")
    private String signalePar;

    @Column(name = "cree_le")
    private LocalDateTime creeLe;
}
