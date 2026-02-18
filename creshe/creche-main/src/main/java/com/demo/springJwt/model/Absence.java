package com.demo.springJwt.model;



import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor



public class Absence {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idAb;


    
    @Column(name = "date")
    private Date date;


    @Column(name = "raison")
    private String raison;

    @Column(name = "statut")
    private String statut;

    
   

    

   
    
}




