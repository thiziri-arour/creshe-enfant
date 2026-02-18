package com.demo.springJwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Absence;


@Repository
public interface  AbsenceRepository extends JpaRepository<Absence,Long>{

    
}
