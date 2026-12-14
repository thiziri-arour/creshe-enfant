package com.demo.springJwt.notification;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.demo.springJwt.model.PointageDto;
import com.demo.springJwt.model.TypePointage;

/**
 * Transmet chaque pointage au service Node.js de notifications, qui le pousse
 * en temps réel au parent via Socket.IO. L'appel part après la validation de
 * la transaction, sur un thread séparé : une panne du service Node ne bloque
 * ni ne fait échouer le pointage.
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient restClient;
    private final String internalKey;

    public NotificationClient(@Value("${notification.service.url}") String baseUrl,
                              @Value("${notification.internal-key:}") String internalKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.internalKey = internalKey;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void surPointage(PointageEnregistre evenement) {
        if (internalKey.isBlank()) {
            log.warn("INTERNAL_API_KEY non défini : notification non envoyée");
            return;
        }
        if (evenement.parentUsername() == null) {
            return;
        }
        try {
            restClient.post()
                    .uri("/internal/notifications")
                    .header("X-Internal-Key", internalKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corps(evenement))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("Service de notifications injoignable : {}", e.getMessage());
        }
    }

    static Map<String, Object> corps(PointageEnregistre evenement) {
        PointageDto p = evenement.pointage();
        String action = p.type() == TypePointage.ARRIVEE ? "est arrivé(e) à la crèche" : "a quitté la crèche";
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("parentUsername", evenement.parentUsername());
        corps.put("type", p.type().name());
        corps.put("enfantId", p.enfantId());
        corps.put("enfantNom", p.enfantNom());
        corps.put("horodatage", p.horodatage().toString());
        corps.put("message", p.enfantNom() + " " + action);
        return corps;
    }
}
