package com.demo.springJwt.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Profil;

@Repository
public interface ProfilRepository extends JpaRepository<Profil , Long>{
    
}
