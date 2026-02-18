package com.demo.springJwt.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.InscriptionEvn;
import com.demo.springJwt.model.InscriptionEvnPk;

@Repository
public interface InscriptionEvnRepository extends JpaRepository<InscriptionEvn, InscriptionEvnPk> {
    // @Query("SELECT i FROM InscriptionEvn i WHERE i.evenement.idE = :evenementId")
    List<InscriptionEvn> findAllByEvenementIdE(@Param("evenementId") Long evenementId);

    // @Query("SELECT i FROM InscriptionEvn i WHERE i.enfant.idEn = :enfantId")
    List<InscriptionEvn> findAllByEnfantIdEn(@Param("enfantId") Long enfantId);
}