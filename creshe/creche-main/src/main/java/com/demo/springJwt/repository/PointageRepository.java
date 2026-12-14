package com.demo.springJwt.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.Pointage;

@Repository
public interface PointageRepository extends JpaRepository<Pointage, Long> {

    List<Pointage> findByEnfantIdEnOrderByHorodatageDesc(Long enfantId);

    List<Pointage> findByHorodatageBetweenOrderByHorodatageDesc(LocalDateTime debut, LocalDateTime fin);

    Optional<Pointage> findFirstByEnfantIdEnAndHorodatageBetweenOrderByHorodatageDesc(
            Long enfantId, LocalDateTime debut, LocalDateTime fin);
}
