package com.microservice.authentcation_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.interfaces.RSAPublicKey;

@RestController
@RequestMapping("/api/well-known")
public class HomeController {

    @Autowired
    private RSAPublicKey publicKey;

    @PreAuthorize("USER")
    @GetMapping("/key")
    public RSAPublicKey getKey() {
        return publicKey;
    }
}
