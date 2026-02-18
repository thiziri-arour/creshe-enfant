package com.demo.springJwt.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Examen;


@Repository
public interface ExamenRepository extends JpaRepository<Examen,Long>{

    

    
}
