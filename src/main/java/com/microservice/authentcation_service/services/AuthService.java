package com.microservice.authentcation_service.services;

import com.microservice.authentcation_service.dtos.LoginRequest;
import com.microservice.authentcation_service.dtos.SignupRequest;
import com.microservice.authentcation_service.models.User;
import com.microservice.authentcation_service.repositories.UserRepo;
import com.microservice.authentcation_service.utils.JwtUtil;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private  AuthenticationManager authenticationManager;


    private Logger logger = LoggerFactory.getLogger(AuthService.class);

    public Optional<String> login(String email, String password) {
        logger.info("In login method");
        logger.debug("email: " + email);
        logger.debug("password: " + password);
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, password);
       try{
           Authentication authentication = authenticationManager.authenticate(authToken);
           SecurityContextHolder.getContext().setAuthentication(authentication);
           return Optional.of(jwtUtil.generateToken(email));
       }
       catch(Exception e){
           logger.debug("Error: {}",e.getMessage());
           return Optional.empty();
       }
    }

   public Optional<String> signup(SignupRequest signupRequest) {
        Optional<User> user = userRepo.findByEmail(signupRequest.getEmail());
        if (user.isPresent()) {
            return Optional.empty();
        }
        User newUser = new User();
        newUser.setEmail(signupRequest.getEmail());
        newUser.setPassword(signupRequest.getPassword());
        newUser.setAddress(signupRequest.getAddress());
        newUser.setPhone(signupRequest.getPhone());
        newUser.setRoles(signupRequest.getRoles());
        userRepo.save(newUser);
       return Optional.of(jwtUtil.generateToken(signupRequest.getEmail()));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));
    }
}
