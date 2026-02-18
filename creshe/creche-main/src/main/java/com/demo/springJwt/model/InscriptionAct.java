package com.demo.springJwt.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;


@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor



    
    @Entity
    @Table(name = "inscriptionact")
    @IdClass(InscriptionActPK.class)
    public class InscriptionAct {
    
        @Id
        @ManyToOne
        @JoinColumn(name = "enfant_id")
        private Enfant enfant;
    
        @Id
        @ManyToOne
        @JoinColumn(name = "activite_id")
        private Activite activite;
    
        @Column(name = "date")
        private Date date;
    
        @Column(name = "ispay")
        private boolean ispay;


    
}