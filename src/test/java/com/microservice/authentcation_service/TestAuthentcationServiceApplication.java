package com.microservice.authentcation_service;

import org.springframework.boot.SpringApplication;

public class TestAuthentcationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(AuthentcationServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
