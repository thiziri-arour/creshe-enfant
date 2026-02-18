package com.demo.springJwt.repository;



import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.demo.springJwt.model.Messages;
import com.demo.springJwt.model.UserApp;


public interface MessagesReposiroty extends JpaRepository<Messages,Long> {
	@Query("SELECT m FROM Messages m WHERE m.type = 'PourAdmin' OR m.type = 'ReponseAdmin'")
	List<Messages> findByTypePourAdminOrReponseAdmin();

	
	@Query("SELECT m " +
		       "FROM Messages m " +
		       "WHERE m.id_emetteur =:id_emetteur")
	List<Messages>findByMyMessages(@Param("id_emetteur") UserApp id_emetteur);
	
	@Query("SELECT m " +
		       "FROM Messages m " +
		       "WHERE m.id_emetteur = :id_emetteur " +
		       "OR m.id_recepteur = :id_recepteur")
		List<Messages> findByMyMessagesAndReponse(
		    @Param("id_emetteur") UserApp id_emetteur,
		    @Param("id_recepteur") Long id_recepteur
		);

	
}
