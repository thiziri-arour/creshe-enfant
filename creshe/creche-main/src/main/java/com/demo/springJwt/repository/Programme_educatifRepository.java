package com.demo.springJwt.repository;

import com.demo.springJwt.model.Programme_educatif;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Programme_educatifRepository extends JpaRepository<Programme_educatif, Long> {
}