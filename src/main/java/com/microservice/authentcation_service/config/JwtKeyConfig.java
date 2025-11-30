package com.microservice.authentcation_service.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.io.IOException;

@Configuration
public class JwtKeyConfig {

    // Properties defined in application.properties
    @Value("${jwt.public-key-loc}")
    private Resource publicKeyResource;

    @Value("${jwt.private-key-loc}")
    private Resource privateKeyResource;

    /**
     * Helper method to read a PEM file resource and strip headers/footers
     * and newlines, returning the raw Base64 string.
     */
    private String readPemResource(Resource resource) throws IOException {
        String content = new String(Files.readAllBytes(resource.getFile().toPath()));
        return content
                .replaceAll("-----BEGIN PRIVATE KEY-----", "")
                .replaceAll("-----END PRIVATE KEY-----", "")
                .replaceAll("-----BEGIN PUBLIC KEY-----", "")
                .replaceAll("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", ""); // Remove all whitespace/newlines
    }

    @Bean
    public RSAPublicKey jwtPublicKey() throws Exception {
        String publicKeyPEM = readPemResource(publicKeyResource);
        byte[] decoded = Base64.getDecoder().decode(publicKeyPEM);

        // Public keys must use X.509 specification
        X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) kf.generatePublic(spec);
    }

    @Bean
    public RSAPrivateKey jwtPrivateKey() throws Exception {
        String privateKeyPEM = readPemResource(privateKeyResource);
        byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);

        // Private keys must use PKCS#8 specification
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) kf.generatePrivate(spec);
    }
}