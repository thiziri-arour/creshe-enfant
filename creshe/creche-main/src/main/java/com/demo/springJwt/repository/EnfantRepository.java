package com.demo.springJwt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Enfant;


@Repository
public interface EnfantRepository extends JpaRepository<Enfant,Long>{

    List<Enfant> findByParentUsername(String username);
}