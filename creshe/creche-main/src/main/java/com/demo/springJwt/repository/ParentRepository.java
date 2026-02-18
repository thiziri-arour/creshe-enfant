package com.demo.springJwt.repository;

import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Parent;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long>{

    @Query("SELECT p FROM parent p WHERE p.username = :username")
    Optional<Parent> findByUsername(String username);
    
}