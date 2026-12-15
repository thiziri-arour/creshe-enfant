package com.demo.springJwt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.springJwt.model.Section;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findAllByOrderByOrdreAscIdAsc();
}
