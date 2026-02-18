package com.demo.springJwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.springJwt.model.Evenement;

public interface EvenementRepository extends JpaRepository<Evenement,Long>{

    
}