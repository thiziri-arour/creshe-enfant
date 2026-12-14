package com.demo.springJwt.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;

import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Enfant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idU")
    private Long idEn;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

   
    @Column(name = "date_of_birth")
    private Date birth;

    
    @Column(name = "gender")
    private String gender;



    @Column(name = "assurance")
    private String assurence;

    
    @Column(name = "medicale")
    private String medicale;

    
    @Column(name = "certifica_naissance")
    private String certifica;
   


   @ManyToOne
   @JsonProperty(access = Access.WRITE_ONLY)
   @JoinColumn(name = "parent_id")

   private Parent parent;

   
    @ManyToMany(mappedBy = "enfants")
    @JsonIgnore
    @Builder.Default
    private Set<Activite> activites = new HashSet<>();

    @ManyToMany(mappedBy = "enfants")
    @JsonIgnore
    @Builder.Default
    private Set<Evenement> evenements  = new HashSet<>();

    
}
