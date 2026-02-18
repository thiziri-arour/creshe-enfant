package com.demo.springJwt.model;


import java.sql.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name="educateur")
@Getter
@Setter
@AllArgsConstructor 
@NoArgsConstructor
public class Educateur extends UserApp {
    
    @Column(name = "type_educateur")
    private String typeEd;

    @OneToMany(mappedBy="educateur",cascade=CascadeType.ALL)
    private List<Programme_educatif> programme_educatifs;


    
    /* @OneToOne(mappedBy= "educateur")
    private Section section ;

    @OneToMany(mappedBy="educateur",cascade=CascadeType.ALL)
    private List<Evaluation> evaluation;
*/

}
   
