package com.demo.springJwt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Parent;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long>{

    Optional<Parent> findByUsername(String username);

    Optional<Parent> findByEmail(String email);
    
}