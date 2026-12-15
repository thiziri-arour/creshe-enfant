package com.demo.springJwt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.springJwt.model.MembreEquipe;

public interface MembreEquipeRepository extends JpaRepository<MembreEquipe, Long> {
    List<MembreEquipe> findAllByOrderByOrdreAscIdAsc();
}
