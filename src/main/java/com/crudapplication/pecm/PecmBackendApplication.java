package com.crudapplication.pecm;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Base64;

@SpringBootApplication
public class PecmBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(PecmBackendApplication.class, args);
	}

}
