package com.demo.springJwt.controller;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.Newsletter;
import com.demo.springJwt.repository.NewsletterRepository;
import com.demo.springJwt.service.NewsletterService;

@RestController
@RequestMapping("/newsletters")
public class NewsletterController {

    @Autowired
    private NewsletterService newsletterService;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @PostMapping("/addnewsletter")
    public String createAndSendNewsletter(@RequestBody Newsletter newsletter) {
        Newsletter savedNewsletter = newsletterRepository.save(newsletter);
        newsletterService.sendNewsletter(savedNewsletter.getId());
        return "Newsletter created and sent successfully";
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNewsletter(@PathVariable Long id) {
        Optional<Newsletter> newsletter = newsletterRepository.findById(id);
        if (newsletter.isPresent()) {
            newsletterRepository.delete(newsletter.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public List<Newsletter> getAllNewsletters() {
        return newsletterRepository.findAll();
    }
}