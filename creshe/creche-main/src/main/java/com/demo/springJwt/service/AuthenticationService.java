package com.demo.springJwt.service;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.AuthenticationResponse;
import com.demo.springJwt.model.LoginDTO;
import com.demo.springJwt.model.Role;
import com.demo.springJwt.model.Token;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.repository.TokenRepository;
import com.demo.springJwt.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final TokenRepository tokenRepository;

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository repository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 TokenRepository tokenRepository,
                                 AuthenticationManager authenticationManager) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenRepository = tokenRepository;
        this.authenticationManager = authenticationManager;
    }

    public AuthenticationResponse register(LoginDTO request) {

        // check if user already exist. if exist than authenticate the user
        // if(repository.findByUsername(request.getUsername()).isPresent()) {
        //     return new AuthenticationResponse(null, "User already exist");
        // }

        UserApp user = repository.findByUsername(request.getUsername()).get();
        // user.setFirstName(request.getFirstName());
        // user.setLastName(request.getLastName());
        // user.setUsername(request.getUsername());
        // user.setPassword(passwordEncoder.encode(request.getPassword()));


        // user.setRole(request.getRole());

        // user = repository.save(user);

        String jwt = jwtService.generateToken(user);

        saveUserToken(jwt, user);

        return new AuthenticationResponse(jwt, "User login was successful");

    }

    public String authenticate(UserApp request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserApp user = repository.findByUsername(request.getUsername()).orElseThrow();
        String jwt = jwtService.generateToken(user);

        revokeAllTokenByUser(user);
        saveUserToken(jwt, user);

        return jwt;

    }
    private void revokeAllTokenByUser(UserApp user) {
        List<Token> validTokens = tokenRepository.findAllTokensByUser(user.getIdU());
        if(validTokens.isEmpty()) {
            return;
        }

        validTokens.forEach(t-> {
            t.setLoggedOut(true);
        });

        tokenRepository.saveAll(validTokens);
    }
    private void saveUserToken(String jwt, UserApp user) {
        Token token = new Token();
        token.setToken(jwt);
        token.setLoggedOut(false);
        token.setUser(user);
        tokenRepository.save(token);
    }
}
