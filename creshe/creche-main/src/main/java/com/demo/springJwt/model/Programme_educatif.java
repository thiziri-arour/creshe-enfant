package com.demo.springJwt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



    @Entity
    @Table(name="programme_educatif")
    @Data 
    @AllArgsConstructor 
    @NoArgsConstructor
    public class Programme_educatif {
    
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id-prog")
        private Long idPro;
    
        @Column(name = "title")
        private String title;
    
        @Lob
        @Column(name = "document")
        private byte[] document;
    
        @ManyToOne 
        @JoinColumn(name = "educateur_id", nullable=false) 
        private Educateur educateur;
    
    }
    
    

