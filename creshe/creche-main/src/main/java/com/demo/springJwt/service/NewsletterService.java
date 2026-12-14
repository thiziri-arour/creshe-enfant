package com.demo.springJwt.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.Newsletter;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.repository.NewsletterRepository;
import com.demo.springJwt.repository.UserRepository;

import java.util.List;

@Service
public class NewsletterService {

    private static final Logger log = LoggerFactory.getLogger(NewsletterService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    /** Envoie la newsletter à tous les comptes ayant un e-mail ; renvoie le nombre d'envois réussis. */
    public int sendNewsletter(Long newsletterId) {
        Newsletter newsletter = newsletterRepository.findById(newsletterId)
                .orElseThrow(() -> new RuntimeException("Newsletter not found"));

        List<UserApp> users = userRepository.findAll();

        int envois = 0;
        for (UserApp user : users) {
            String to = user.getEmail();
            if (to == null || to.isBlank()) {
                continue;
            }
            String subject = newsletter.getSubject();
            String body = "Bonjour " + (user.getFirstName() == null ? "" : user.getFirstName()) + ",\n\n"
                    + newsletter.getContent();
            try {
                sendEmail(to, subject, body);
                envois++;
            } catch (MailException e) {
                log.warn("Newsletter non envoyée au compte {} ({})", user.getIdU(), e.getClass().getSimpleName());
            }
        }
        return envois;
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
