package com.demo.springJwt.model;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@AllArgsConstructor 
@NoArgsConstructor

public class ChildDto {
    
    private Long idEn;
    private String firstName;
    private String lastName;
    private Date birth;
    private String gender;
    private String assurence;
    private String medicale;
    private String certifica;
    private Long idp;




}
