package com.demo.springJwt.controller;

import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Preins;
import com.demo.springJwt.repository.PreinsRepository;
import com.demo.springJwt.service.PreinsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mashape.unirest.http.exceptions.UnirestException;

@RestController
@RequestMapping("/preins")
@CrossOrigin("http://localhost:3000 ")
public class PreinsController {

    @Autowired
    private PreinsService preinsService;
  @Autowired
    private PreinsRepository preinsRepository;

   
    @PostMapping("/add")
    public String createPreinsWithPayment(@RequestBody Preins preins) throws UnirestException, JsonProcessingException {
        return preinsService.createPreinsWithPayment(preins);
    }


    // @PostMapping("/valide")
    // public void validepay(@RequestBody String Pay){
    //     System.out.println(Pay);
    //     System.out.println("Pay");
    // }

    //  @PostMapping("/valide")
    // public ResponseEntity<String> validePreins(@RequestBody String pay) {
    //     JSONObject responseBodyJson = new JSONObject(pay);
    //     JSONObject data = responseBodyJson.getJSONObject("data");
    //     JSONObject meta = data.getJSONObject("metadata");

    //     if (meta.has("id")) {
    //         Integer registerId = meta.getInt("preinsId");
    //         preinsService.validePreins(payload);
    //     }

    //     return ResponseEntity.ok("valide");
    // }



    
/*
   @PostMapping("/preins")
public String newPreins () throws UnirestException, JsonProcessingException {
    
    
    return preinsService.createPreinsWithPayment();

    }



 
*/

@PostMapping("/valide")
    public void validepay(@RequestBody String Pay){

      JSONObject jSONObject =new JSONObject(Pay);
      JSONObject data = jSONObject.getJSONObject("data");
      JSONObject meta = (JSONObject) data.get("metadata");
      Long id=(Long)meta.getLong("idpre");
      System.out.println("id8888888888888888888888888888888888888888888888888888888888888888");
        System.out.println(id);
        System.out.println("id8888888888888888888888888888888888888888888888888888888888888888");

Preins preins= preinsRepository.findById(id).get();

preins.setPrepaiment(true);
preinsRepository.save(preins);

    }
    


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/Allpreins")
    public List<Preins> getPreins(){
        return preinsRepository.findAll();

    }
  
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePreinscription(@PathVariable Long id) {
        // Vérifier si la préinscription existe
        if (!preinsRepository.existsById(id)) {
            return new ResponseEntity<>("Préinscription non trouvée", HttpStatus.NOT_FOUND);
        }

       
        preinsRepository.deleteById(id);
        return new ResponseEntity<>("Préinscription supprimée avec succès", HttpStatus.OK);
    }
    

}


