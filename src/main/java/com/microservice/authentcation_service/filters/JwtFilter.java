package com.microservice.authentcation_service.filters;

import com.microservice.authentcation_service.models.User;
import com.microservice.authentcation_service.services.CustomUserDetailsService;
import com.microservice.authentcation_service.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    // Inject the service to load user details
    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    private Logger logger = LoggerFactory.getLogger(JwtFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
       final String authHeader = request.getHeader("Authorization");
       String token = null;
       String email = null;
       if (authHeader != null && authHeader.startsWith("Bearer ")) {
              token = authHeader.substring(7);
              try{
                  email = jwtUtil.extractEmail(token);
              }
              catch (Exception e){
                  logger.error("Error during execution of jwt filter {}",e.getMessage());
              }
       }

       if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
           logger.debug("email: {}",email);
           User user = this.customUserDetailsService.loadUserByUsername(email);

           if(jwtUtil.validateToken(token,user)){
               UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
               authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
               SecurityContextHolder.getContext().setAuthentication(authentication);
               logger.debug("claims: {}",authentication.getAuthorities());
               logger.debug("Authentication Success");
           }
       }

       filterChain.doFilter(request,response);
    }
}
