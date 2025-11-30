package com.microservice.authentcation_service.controllers;

import com.fasterxml.jackson.annotation.OptBoolean;
import com.microservice.authentcation_service.dtos.LoginRequest;
import com.microservice.authentcation_service.dtos.SignupRequest;
import com.microservice.authentcation_service.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody LoginRequest loginRequest){
        Optional<String> token = authService.login(loginRequest.getEmail(), loginRequest.getPassword());
        return handleHeadersAndResponse(token);
    }

    @PostMapping("/signup")
    public ResponseEntity<Object> signup(@RequestBody SignupRequest signupRequest){
        Optional<String>  token = authService.signup(signupRequest);
        return handleHeadersAndResponse(token);
    }

    private ResponseEntity<Object> handleHeadersAndResponse(Optional<String> token){
        if (token.isPresent()) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", token.get());
            return new ResponseEntity<>(headers, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
}
