package com.demo.springJwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.demo.springJwt.model.AuthenticationResponse;
import com.demo.springJwt.model.LoginDTO;
import com.demo.springJwt.model.UserApp;
import com.demo.springJwt.repository.UserRepository;
import com.demo.springJwt.service.AuthenticationService;

@RestController
@CrossOrigin("http://localhost:3000 ")
public class AuthenticationController {

    private final AuthenticationService authService;

    @Autowired
    UserRepository userRepository;

    public AuthenticationController(AuthenticationService authService) {
        this.authService = authService;
    }

//login
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> register(
            @RequestBody LoginDTO request
            ) {
        return ResponseEntity.ok(authService.register(request));
    }

    // @PostMapping("/auth/login")
    // public ResponseEntity<String> login(
    //         @RequestBody LoginDTO request
    // ) {
    //     System.out.println(request.getUsername());
    //     UserApp user= userRepository.findByUsername(request.getUsername()).get();
    //     return ResponseEntity.ok(authService.authenticate(user));
    // }
}
