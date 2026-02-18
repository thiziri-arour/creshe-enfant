package com.demo.springJwt.service;


import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    public void sendNewsletter(Long newsletterId) {
        Newsletter newsletter = newsletterRepository.findById(newsletterId)
                .orElseThrow(() -> new RuntimeException("Newsletter not found"));

        List<UserApp> users = userRepository.findAll();

        for (UserApp user : users) {
            String to = user.getEmail();
            String subject = newsletter.getSubject();
            String body = "Dear " + user.getFirstName() + ",\n\n" + newsletter.getContent();

            sendEmail(to, subject, body);
        }
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
