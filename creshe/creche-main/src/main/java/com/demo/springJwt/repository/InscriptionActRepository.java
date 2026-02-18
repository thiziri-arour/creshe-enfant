
package com.demo.springJwt.repository;
import java.util.List;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.springJwt.model.InscriptionAct;
import com.demo.springJwt.model.InscriptionActPK;

@Repository
public interface InscriptionActRepository extends JpaRepository<InscriptionAct,InscriptionActPK> {

    List<InscriptionAct> findAllByActiviteIdA(Long id);
    List<InscriptionAct> findAllByEnfantIdEn(Long id);

    

    
}