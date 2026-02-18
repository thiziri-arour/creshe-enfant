package com.demo.springJwt.model;




    
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;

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


public class Profil {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idP")
    private Long idP;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

   
    @Column(name = "date_of_birth")
    private Date birth;

    @Column(name = "genre")
    private String genre;
    
    @Column(name = "image")
    private String image;



    @Column(name = "type")
    private String type;

    





    
}

    

