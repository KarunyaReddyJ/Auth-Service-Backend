package com.microservice.authentcation_service.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(nullable = false)
    private String username;
    @Column(nullable = false, unique = true)
    private String password;
    @Column(unique = true,nullable = false)
    private String email;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> roles;
    @Column(length = 255)
    private String address;
    private String phone;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(SimpleGrantedAuthority::new) // Convert each role String to a SimpleGrantedAuthority
                .collect(Collectors.toList());
    }
}
