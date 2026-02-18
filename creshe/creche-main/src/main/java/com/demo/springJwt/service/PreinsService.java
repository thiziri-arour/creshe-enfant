package com.demo.springJwt.service;

import java.util.HashMap;
import java.util.Map;

import com.demo.springJwt.model.Preins;
import com.demo.springJwt.repository.PreinsRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;

@Service
public class PreinsService {



@Autowired
    private  PreinsRepository preinsRepository;




    public String createPreinsWithPayment(Preins preins) throws UnirestException, JsonProcessingException {
        
        Preins savedPreins = preinsRepository.save(preins);

        Map<String, Object> requestBody = new HashMap<>();
        Map<String, Object> item = new HashMap<>();
        Map<String, Object> meta= new HashMap<>();
        meta.put("idpre", savedPreins.getIdU());
      
        item.put("price", "01hwxdg85zqxtfyd0n0v25xcja");
        item.put("quantity", 1);
        requestBody.put("items", new Object[] { item });
        requestBody.put("metadata", meta);
        requestBody.put("success_url", "https://your-cool-website.com/payments/success");
   
ObjectMapper objectMapper = new ObjectMapper();

String requestBodyJson = objectMapper.writeValueAsString(requestBody);


       HttpResponse<JsonNode> response = Unirest.post("https://pay.chargily.net/test/api/v2/checkouts")
 .header("Authorization", "Bearer test_sk_zM6JrQRgakLBxr9e8EQL3UnEqz5Dvp5aBiZ4cibW")
 .header("Content-Type", "application/json")
 .body(requestBodyJson)
 .asJson();


       return response.getBody().toString();
    }

/* 
    public String createPreinsWithPayment() throws UnirestException, JsonProcessingException {
      // Création de la préinscription avec le paiement
      Map<String, Object> requestBody = new HashMap<>();
      Map<String, Object> item = new HashMap<>();
      item.put("price", "01hwxdg85zqxtfyd0n0v25xcja");
      item.put("quantity", 1);
      requestBody.put("items", new Object[]{item});
      requestBody.put("success_url", "https://your-cool-website.com/payment/success");

      ObjectMapper objectMapper = new ObjectMapper();
      String requestBodyJson = objectMapper.writeValueAsString(requestBody);

      HttpResponse<JsonNode> response = Unirest.post("https://pay.chargily.net/test/api/v2/checkouts")
              .header("Authorization", "Bearer test_sk_zM6JrQRgakLBxr9e8EQL3UnEqz5Dvp5aBiZ4cibW")
              .header("Content-Type", "application/json")
              .body(requestBodyJson)
              .asJson();


              int statusCode = response.getStatus();
              if (statusCode >= 200 && statusCode < 300) {
                  // Si le code de statut est dans la plage 2xx, le paiement est réussi
                  // Vous pouvez effectuer des actions supplémentaires ici si nécessaire
                  String paymentLink = response.getBody().getObject().getString("checkout_url");
                  return paymentLink;
              } else {
                  // Si le paiement échoue, vous pouvez gérer cela ici
                  return "Échec du paiement : " + statusCode + " - " + response.getStatusText();
              }
            }

  

  public void updatePreinsPaymentStatus(String paymentResponse) {
      // Analyser la réponse de paiement et extraire les informations pertinentes
      // Mettre à jour l'attribut prepaiment à true dans la base de données pour la préinscription correspondante
      // Vous devez implémenter cette méthode en fonction de la structure de la réponse de paiement que vous recevez
  }

/* 
   public String createPreinsWithPayment() throws UnirestException, JsonProcessingException {

      

        Map<String, Object> requestBody = new HashMap<>();
        Map<String, Object> item = new HashMap<>();
       

      
        item.put("price", "01hwxdg85zqxtfyd0n0v25xcja");
        item.put("quantity", 1);
        requestBody.put("items", new Object[] { item });

        requestBody.put("success_url", "https://your-cool-website.com/payments/success");
   
ObjectMapper objectMapper = new ObjectMapper();

String requestBodyJson = objectMapper.writeValueAsString(requestBody);


       HttpResponse<JsonNode> response = Unirest.post("https://pay.chargily.net/test/api/v2/checkouts")
 .header("Authorization", "Bearer test_sk_zM6JrQRgakLBxr9e8EQL3UnEqz5Dvp5aBiZ4cibW")
 .header("Content-Type", "application/json")
 .body(requestBodyJson)
 .asJson();



    System.out.println("*****************************************************");
    System.out.println(response.getBody().toString());
       System.out.println("*****************************************************");

       return response.getBody().toString();
   }



    
    
/*HttpResponse<String> response = Unirest.post("https://pay.chargily.net/test/api/v2/products")
  .header("Authorization", "Bearer <YOUR_SECRET_KEY_HERE>")
  .header("Content-Type", "application/json")
  .body("{\n  \"name\": \"Super Product\"\n}")
  .asString(); */
 


    
    
}





        
    


