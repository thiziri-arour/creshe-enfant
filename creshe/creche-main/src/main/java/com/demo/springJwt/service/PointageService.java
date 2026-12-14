package com.demo.springJwt.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.Pointage;
import com.demo.springJwt.model.PointageDto;
import com.demo.springJwt.model.PointageRequest;
import com.demo.springJwt.model.TypePointage;
import com.demo.springJwt.notification.PointageEnregistre;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.repository.PointageRepository;

@Service
public class PointageService {

    public static final String QR_PREFIX = "CRECHE-ENFANT-";

    private final PointageRepository pointageRepository;
    private final EnfantRepository enfantRepository;

    private final ApplicationEventPublisher eventPublisher;

    public PointageService(PointageRepository pointageRepository, EnfantRepository enfantRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.pointageRepository = pointageRepository;
        this.enfantRepository = enfantRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PointageDto pointer(PointageRequest request, String educateurUsername) {
        if (request.type() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le type (ARRIVEE ou DEPART) est obligatoire");
        }
        Long enfantId = resoudreEnfantId(request);
        Enfant enfant = enfantRepository.findById(enfantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable"));

        Pointage pointage = Pointage.builder()
                .enfant(enfant)
                .type(request.type())
                .horodatage(LocalDateTime.now())
                .pointePar(educateurUsername)
                .build();
        PointageDto dto = PointageDto.from(pointageRepository.save(pointage));
        String parentUsername = enfant.getParent() == null ? null : enfant.getParent().getUsername();
        eventPublisher.publishEvent(new PointageEnregistre(dto, parentUsername));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<PointageDto> historique(Long enfantId) {
        return pointageRepository.findByEnfantIdEnOrderByHorodatageDesc(enfantId)
                .stream().map(PointageDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PointageDto> aujourdhui() {
        LocalDate jour = LocalDate.now();
        return pointageRepository
                .findByHorodatageBetweenOrderByHorodatageDesc(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay())
                .stream().map(PointageDto::from).toList();
    }

    /** Dernier pointage du jour pour un enfant : sert à savoir s'il est présent. */
    @Transactional(readOnly = true)
    public Optional<TypePointage> dernierPointageDuJour(Long enfantId) {
        LocalDate jour = LocalDate.now();
        return pointageRepository
                .findFirstByEnfantIdEnAndHorodatageBetweenOrderByHorodatageDesc(
                        enfantId, jour.atStartOfDay(), jour.plusDays(1).atStartOfDay())
                .map(Pointage::getType);
    }

    private Long resoudreEnfantId(PointageRequest request) {
        if (request.enfantId() != null) {
            return request.enfantId();
        }
        String qr = request.qrCode();
        if (qr != null && qr.startsWith(QR_PREFIX)) {
            try {
                return Long.parseLong(qr.substring(QR_PREFIX.length()));
            } catch (NumberFormatException ignored) {
                // traité ci-dessous
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indiquer enfantId ou un QR code valide");
    }
}
