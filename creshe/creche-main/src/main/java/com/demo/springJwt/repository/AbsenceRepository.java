package com.demo.springJwt.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Absence;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    List<Absence> findByEnfantIdEnOrderByDateDesc(Long enfantId);

    List<Absence> findByDate(LocalDate date);

    List<Absence> findByDateGreaterThanEqualOrderByDateAsc(LocalDate depuis);

    boolean existsByEnfantIdEnAndDate(Long enfantId, LocalDate date);
}
