package com.demo.springJwt.model;

import java.sql.Date;

import lombok.Data;

@Data
public class AddUserDto {
    
     private Date birth;
     private Integer phoneNum;
    private String firstName;
    private String adress;
    private String lastName;
    private String username;
    private String password;
    private String email;
    private String role;

   
}