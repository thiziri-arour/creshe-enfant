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
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Demande de préinscription déposée par une famille depuis le site public. */
@Entity
@Table(name = "preins")
@Getter
@Setter
@NoArgsConstructor
public class Preins {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idU;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate birth;

    @Column(name = "gender")
    private String gender;

    @Column(name = "section_id")
    private Long sectionId;

    @Column(name = "first_name_parent")
    private String firstNameP;

    @Column(name = "last_name_parent")
    private String lastNameP;

    @Column(name = "email")
    private String email;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "adress")
    private String adress;

    @Column(name = "message", length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    private StatutPreinscription statut;

    @Column(name = "demande_le")
    private LocalDateTime demandeLe;
}
