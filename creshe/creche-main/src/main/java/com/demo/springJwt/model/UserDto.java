package com.demo.springJwt.model;
import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import lombok.Builder;

@Data 
@AllArgsConstructor 
@NoArgsConstructor
@Builder
@Getter
@Setter

public class UserDto {
    

    private Long idU;
    private String firstName;

    
    private String lastName;

   
    private String username;

    
    private String password;

   private Date birth;

 
    private String email;

    
    private String adress;
    
    
  
    private Integer phoneNum;

 
    private String image;

 
    private Role role;
    
    public Long getIdU() {
        return idU;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public Date getBirth() {
        return birth;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getAdress() {
        return adress;
    }
    
    public Integer getPhoneNum() {
        return phoneNum;
    }
    
    public String getImage() {
        return image;
    }
    
    public Role getRole() {
        return role;
    }

}

