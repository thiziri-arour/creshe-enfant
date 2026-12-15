package com.demo.springJwt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.springJwt.model.ThemeProgramme;

public interface ThemeProgrammeRepository extends JpaRepository<ThemeProgramme, Long> {
    List<ThemeProgramme> findAllByOrderByOrdreAscIdAsc();
}
