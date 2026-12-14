package com.demo.springJwt.model;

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

/** Arrivée ou départ d'un enfant, enregistré par un éducateur. */
@Entity
@Table(name = "pointage")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pointage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enfant_id")
    private Enfant enfant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypePointage type;

    @Column(nullable = false)
    private LocalDateTime horodatage;

    /** Nom d'utilisateur de l'éducateur qui a pointé. */
    @Column(name = "pointe_par")
    private String pointePar;
}
