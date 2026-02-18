package com.demo.springJwt.model;


import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inscriptionevn")
@IdClass(InscriptionEvnPk.class)
public class InscriptionEvn {
    @Id
    @ManyToOne
    @JoinColumn(name = "enfant_id")
    private Enfant enfant;

    @Id
    @ManyToOne
    @JoinColumn(name = "evenement_id")
    private Evenement evenement;

    @Column(name = "date")
    private Date date;

   
}