package com.demo.springJwt.controller;

import org.apache.tomcat.util.http.parser.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.service.BadgeService;
import com.demo.springJwt.service.EnfantService;

import java.io.IOException;
import java.sql.Date;
import java.util.Optional;

@RestController
@RequestMapping("/badges")
public class BadgeController {
 

    @Autowired
    private EnfantRepository enfantRepository;
    private EnfantService enfantService;

    

   


    @Autowired
    private BadgeService badgeService;
    
    @PostMapping("/add/{enfantId}")
    public ResponseEntity<byte[]> addBadge(@PathVariable Long enfantId) {
        try {
            byte[] badgeImage = badgeService.addBadge(enfantId);
            return ResponseEntity.ok().contentType(org.springframework.http.MediaType.IMAGE_PNG).body(badgeImage);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }





// public BadgeController(BadgeService badgeService) {
//     this.badgeService = badgeService;
// }
// @PostMapping
// public ResponseEntity<Badge> createBadge(@RequestParam String firstName,
//                                          @RequestParam String lastName,
//                                          @RequestParam Date dateOfBirth,
//                                          @RequestParam Long enfantId) {
//     // Récupérer l'enfant par son ID
//     Optional<Enfant> optionalEnfant = enfantRepository.findById(enfantId);
    
//     if (optionalEnfant.isPresent()) {
//         Enfant enfant = optionalEnfant.get();

//         // Créez le badge avec les informations fournies
//         Badge badge = badgeService.createBadge(firstName, lastName, dateOfBirth, enfant);

//         return new ResponseEntity<>(badge, HttpStatus.CREATED);
//     } else {
//         return new ResponseEntity<>(HttpStatus.NOT_FOUND); // Enfant non trouvé
//     }
// }


    // private QrCodeGeneratorService qrCodeGeneratorService;
    // @PostMapping("/create/{enfantId}")
    // public ResponseEntity<Badge> createBadgeForEnfant(@PathVariable Long enfantId) {
    //     // Récupérer l'enfant en fonction de son ID
    //     Optional<Enfant> optionalEnfant = enfantService.getEnfantById(enfantId);
    //     if (!optionalEnfant.isPresent()) {
    //         return ResponseEntity.notFound().build(); // L'enfant n'existe pas avec cet ID
    //     }

    //     Enfant enfant = optionalEnfant.get();

    //     // Créer un badge pour l'enfant
    //     Badge badge = badgeService.createBadgeForEnfant(enfant);
    //     if (badge == null) {
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // Échec de création du badge
    //     }

    //     return ResponseEntity.status(HttpStatus.CREATED).body(badge);
    // }

    // @GetMapping("/info/{qrCode}")
    // public ResponseEntity<Enfant> getEnfantInfoByQRCode(@PathVariable String qrCode) {
    //     // Récupérer l'enfant correspondant au code QR
    //     Badge badge = badgeService.getBadgeByQRCode(qrCode);

    //     if (badge != null) {
    //         Enfant enfant = badge.getEnfant();
    //         return ResponseEntity.ok().body(enfant);
    //     } else {
    //         return ResponseEntity.notFound().build(); // Aucun enfant trouvé pour ce code QR
    //     }
    // }



  /*  @PostMapping("/create/{enfantId}")
    public ResponseEntity<Badge> createBadgeForEnfant(@PathVariable Long enfantId) {
        // Récupérer l'enfant en fonction de son ID
        Optional<Enfant> optionalEnfant = enfantService.getEnfantById(enfantId);
        if (!optionalEnfant.isPresent()) {
            return ResponseEntity.notFound().build(); // L'enfant n'existe pas avec cet ID
        }

        Enfant enfant = optionalEnfant.get();

        // Créer un badge pour l'enfant
        Badge badge = badgeService.createBadgeForEnfant(enfant);
        return ResponseEntity.status(HttpStatus.CREATED).body(badge);
    }





    @GetMapping("/info/{qrCode}")
    public ResponseEntity<Enfant> getEnfantInfoByQRCode(@PathVariable String qrCode) {
 
        Badge badge = badgeService.getBadgeByQRCode(qrCode);

        if (badge != null) {
            Enfant enfant = badge.getEnfant();
            return ResponseEntity.ok().body(enfant);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    /* 
    @PostMapping("/create/{enfantId}")
    public ResponseEntity<String> createBadgeForEnfant(@PathVariable Long enfantId) {
        Optional<Enfant> enfantOptional = enfantService.getEnfantById(enfantId);
        if (enfantOptional.isPresent()) {
            Enfant enfant = enfantOptional.get();
            Badge badge = badgeService.createBadge(enfant);
            return ResponseEntity.status(HttpStatus.CREATED).body("Badge created successfully with QR code: " + badge.getQrCode());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Enfant with ID " + enfantId + " not found");
        }
    }
   */
}
