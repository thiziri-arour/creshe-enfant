package com.demo.springJwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Activite;

@Repository
public interface ActiviteRepository extends JpaRepository<Activite,Long>{

    

    
}