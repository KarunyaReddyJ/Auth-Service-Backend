package com.microservice.authentcation_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequest extends LoginRequest {
    private String username;
    private String address;
    private String phone;
    private List<String> roles;
}
