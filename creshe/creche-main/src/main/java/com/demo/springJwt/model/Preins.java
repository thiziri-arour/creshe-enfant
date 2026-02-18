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
    private Date birth;

    
    @Column(name = "gender")
    private String gender;

    
    
    @Column(name = "section")
    private String section;

    
    @Column(name = "first_name_parent")
    private String firstNameP;
    
    @Column(name = "last_name_parent")
    private String lastNamep;

    @Column(name = "email")
    private String email;
    


    @Column(name = "adress")
    private String adress;
     
    @Column(name = "phone_num")
    private int num;
    

    
    @Column(name = "prepaiment")
    private boolean prepaiment;
}
