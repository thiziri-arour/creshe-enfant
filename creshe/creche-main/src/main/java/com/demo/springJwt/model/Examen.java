package com.demo.springJwt.model;


import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

public class Examen {

      @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEX")
    private Long idEX;

    @Column(name = "matiere")
    private String matiere;

    @Column(name = "date")
    private Date date;

    
    
}
