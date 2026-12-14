package com.demo.springJwt.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;



import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor



public class Activite {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idA;

    @Column(name = "name")
    private String Name;

    @Column(name = "description")
    private String description;
    
    @Column(name = "image")
    private String image;
    
    @Column(name = "date")
    private Date date;

    
    @Column(name = "type")
    private String type;


@ManyToMany
    @JoinTable(
        name = "inscriptionact",
        joinColumns = @JoinColumn(name = "activite_id"),
        inverseJoinColumns = @JoinColumn(name = "enfant_id"))
    @JsonIgnore
    private Set<Enfant> enfants = new HashSet<>();


   
    

    /** Nombre d'enfants inscrits (la liste nominative est réservée au personnel). */
    @JsonProperty("nbInscrits")
    public int getNbInscrits() {
        return enfants == null ? 0 : enfants.size();
    }
}
