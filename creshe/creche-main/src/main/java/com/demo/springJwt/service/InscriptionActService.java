package com.demo.springJwt.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import com.demo.springJwt.model.InscriptionAct;
import com.demo.springJwt.repository.InscriptionActRepository;

@Service
public class InscriptionActService {
    @Autowired
    private InscriptionActRepository inscriptionActRepository;

    public List<InscriptionAct> getAllInscriptions() {
        return inscriptionActRepository.findAll();
    }



    public InscriptionAct addInscription(InscriptionAct inscription) {
        return inscriptionActRepository.save(inscription);
    }


    
    // public String createPreinsWithPaymentact(InscriptionAct inscriptionAct) {
    //     try {
    //         InscriptionAct savedAInscriptionAct = inscriptionActRepository.save(inscriptionAct);
    //         Map<String, Object> requestBody = new HashMap<>();
    //         Map<String, Object> item = new HashMap<>();
    //         item.put("price", "01hwxdg85zqxtfyd0n0v25xcja");
    //         item.put("quantity", 1);
    //         requestBody.put("items", new Object[] { item });
    //         requestBody.put("success_url", "https://your-cool-website.com/payments/success");
    //         ObjectMapper objectMapper = new ObjectMapper();
    //         String requestBodyJson = objectMapper.writeValueAsString(requestBody);
    //         HttpResponse<JsonNode> response = Unirest.post("https://pay.chargily.net/test/api/v2/checkouts")
    //                 .header("Authorization", "Bearer test_sk_zM6JrQRgakLBxr9e8EQL3UnEqz5Dvp5aBiZ4cibW")
    //                 .header("Content-Type", "application/json")
    //                 .body(requestBodyJson)
    //                 .asJson();
    //         return response.getBody().toString();
    //     } catch (UnirestException e) {
    //         e.printStackTrace();
    //         // Gérer l'exception UnirestException
    //         return "Une erreur s'est produite lors de l'appel à l'API Chargily : " + e.getMessage();
    //     } catch (JsonProcessingException e) {
    //         e.printStackTrace();
    //         // Gérer l'exception JsonProcessingException
    //         return "Une erreur s'est produite lors de la sérialisation du corps de la requête JSON : " + e.getMessage();
    //     }
    }
