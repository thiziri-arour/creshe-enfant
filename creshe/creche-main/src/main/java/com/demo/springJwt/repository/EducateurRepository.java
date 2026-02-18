package com.demo.springJwt.repository;

import com.demo.springJwt.model.Educateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EducateurRepository extends JpaRepository<Educateur, Long> {
}