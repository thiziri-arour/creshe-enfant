package com.demo.springJwt.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.PointageDto;
import com.demo.springJwt.model.PointageRequest;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.service.PointageService;
import com.demo.springJwt.service.QrCodeGeneratorService;

@RestController
@RequestMapping("/pointages")
public class PointageController {

    private final PointageService pointageService;
    private final EnfantRepository enfantRepository;
    private final QrCodeGeneratorService qrCodeGeneratorService;

    public PointageController(PointageService pointageService,
                              EnfantRepository enfantRepository,
                              QrCodeGeneratorService qrCodeGeneratorService) {
        this.pointageService = pointageService;
        this.enfantRepository = enfantRepository;
        this.qrCodeGeneratorService = qrCodeGeneratorService;
    }

    /** Réservé aux rôles EDUCATEUR et ADMIN (voir SecurityConfig). */
    @PostMapping
    public ResponseEntity<PointageDto> pointer(@RequestBody PointageRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pointageService.pointer(request, auth.getName()));
    }

    /** Historique d'un enfant : un parent ne voit que ses propres enfants. */
    @GetMapping("/enfant/{id}")
    public List<PointageDto> historique(@PathVariable Long id, Authentication auth) {
        verifierAcces(id, auth);
        return pointageService.historique(id);
    }

    /** Journal du jour, réservé aux rôles EDUCATEUR et ADMIN. */
    @GetMapping("/aujourdhui")
    public List<PointageDto> aujourdhui() {
        return pointageService.aujourdhui();
    }

    /** QR code de pointage d'un enfant (contenu : CRECHE-ENFANT-{id}). */
    @GetMapping(value = "/qrcode/{enfantId}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qrCode(@PathVariable Long enfantId) throws IOException {
        if (!enfantRepository.existsById(enfantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable");
        }
        return qrCodeGeneratorService.generateQrCodeImage(PointageService.QR_PREFIX + enfantId, 250, 250);
    }

    /** Personnel (EDUCATEUR/ADMIN) : accès libre. Parent : seulement ses enfants. Sinon 403. */
    private void verifierAcces(Long enfantId, Authentication auth) {
        if (aRole(auth, "EDUCATEUR") || aRole(auth, "ADMIN")) {
            return;
        }
        if (aRole(auth, "PARENT")) {
            Enfant enfant = enfantRepository.findById(enfantId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enfant introuvable"));
            if (enfant.getParent() != null && auth.getName().equals(enfant.getParent().getUsername())) {
                return;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static boolean aRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }
}
