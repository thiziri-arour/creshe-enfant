package com.demo.springJwt.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.demo.springJwt.model.Role;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.repository.UserRepository;

/**
 * Crée le premier compte administrateur au démarrage si ADMIN_USERNAME et
 * ADMIN_PASSWORD sont définis et que ce compte n'existe pas encore.
 * L'admin peut ensuite créer les éducateurs.
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${application.admin.username:}")
    private String username;

    @Value("${application.admin.password:}")
    private String password;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank() || userRepository.existsByUsername(username)) {
            return;
        }
        UserApp admin = UserApp.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .firstName("Admin")
                .lastName("Crèche")
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);
        log.info("Compte administrateur '{}' créé", username);
    }
}
