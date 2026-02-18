package com.demo.springJwt.model;

import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Evenement {

      @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idE;

    @Column(name = "name")
    private String Name;

    @Column(name = "description")
    private String description;

    
    @Column(name = "date")
    private Date date;

    @ManyToMany
    @JoinTable(
        name = "inscriptionevn",
        joinColumns = @JoinColumn(name = "evenement_id"),
        inverseJoinColumns = @JoinColumn(name = "enfant_id"))
    private Set<Enfant> enfants = new HashSet<>();
}