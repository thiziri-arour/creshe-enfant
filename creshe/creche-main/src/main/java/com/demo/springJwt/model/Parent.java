package com.demo.springJwt.model;


import java.sql.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="parent")
@Data 
@Getter 
@Setter
@AllArgsConstructor 
@NoArgsConstructor


public class Parent extends UserApp{

   
    @Column(name = "relation_avec_enfant")
    private String relation; 



    
    @OneToMany(mappedBy="parent",cascade=CascadeType.ALL)
    private List<Enfant> enfant;

/* @OneToMany(mappedBy="parent",cascade=CascadeType.ALL)
    private List<Absence> absence;

    @OneToMany(mappedBy="parent",cascade=CascadeType.ALL)
    private List<Enfant> enfant;

    @OneToMany(mappedBy="parent",cascade=CascadeType.ALL)
    private List<Paiment> paiment; */
 
 
 
   
    

}
