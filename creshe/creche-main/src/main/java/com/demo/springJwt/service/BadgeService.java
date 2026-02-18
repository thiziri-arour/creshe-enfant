package com.demo.springJwt.service;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.repository.EnfantRepository;

import java.io.IOException;
import java.sql.Date;
import java.util.UUID;
 import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
 import java.util.UUID;




 @Service
public class BadgeService {
    // @Autowired
    // private BadgeRepository badgeRepository;

    @Autowired
    private QrCodeGeneratorService qrCodeGeneratorService;
    
    @Autowired
    private EnfantRepository enfantRepository;
     // Assuming EnfantRepository is a repository for Enfant entities
    
    // public byte[] addBadge(Long enfantId) throws IOException {
    //     Enfant enfant = enfantRepository.findById(enfantId).orElse(null);
    //     if (enfant == null) {
    //         throw new IllegalArgumentException("Enfant with ID " + enfantId + " not found");
    //     }

    //     String content = enfant.getIdU() + " " + enfant.getFirstName() + " " + enfant.getLastName();
    //     int width = 200;
    //     int height = 200;
    //     byte[] qrCodeImage = qrCodeGeneratorService.generateQrCodeImage(content, width, height);

    //     Badge badge = new Badge();
    //     badge.setImage(qrCodeImage);
    //     badge.setEnfant(enfant);
    //     badgeRepository.save(badge);

    //     return qrCodeImage;
    // }


    public byte[] addBadge(Long enfantId) throws IOException {
        // Retrieve Enfant details from the database
        Enfant enfant = enfantRepository.findById(enfantId).orElse(null);
        if (enfant == null) {
            throw new IllegalArgumentException("Enfant with ID " + enfantId + " not found");
        }
        
        // Construct content for the QR code (e.g., using ID, first name, and last name)
        String content = enfant.getIdEn() + " " + enfant.getFirstName() + " " + enfant.getLastName();
        
        // Generate QR code for the Enfant
        int width = 200; // Adjust the desired width of the QR code
        int height = 200; // Adjust the desired height of the QR code
        return qrCodeGeneratorService.generateQrCodeImage(content, width, height);
    }
}