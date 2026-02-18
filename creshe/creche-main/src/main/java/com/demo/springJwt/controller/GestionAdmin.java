package com.demo.springJwt.controller;


import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Messages;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.repository.MessagesReposiroty;


@RestController
@RequestMapping("/chat")
@CrossOrigin("http://localhost:3000 ")
public class GestionAdmin {

     @Autowired
	    private MessagesReposiroty messagesReposiroty;
        
    @PostMapping("/reclamer")
    public Messages createMassageClient(@RequestBody Messages messages) {
        messages.setDate_envoi(LocalDate.now());
        messages.setType("PourAdmin");
        return messagesReposiroty.save(messages);
    }
    
    @GetMapping("/reclamationPourAdmin")
    public List< Messages >getMassagePourAdmin() {
        return messagesReposiroty.findByTypePourAdminOrReponseAdmin();
    }
    
    @GetMapping("/myReclamation/{id_emetteur}/{id_recepteur}")
    public List<Messages> getMyMessages(
        @PathVariable("id_emetteur") UserApp id_emetteur,
        @PathVariable("id_recepteur") Long id_recepteur
    ) {
        return messagesReposiroty.findByMyMessagesAndReponse(id_emetteur, id_recepteur);
    }

    @PostMapping("/reponseDeAdmin")
    public Messages createMassageAdmin(@RequestBody Messages messages) {
        messages.setDate_envoi(LocalDate.now());
        messages.setType("ReponseAdmin");
        return messagesReposiroty.save(messages);
    }
}
