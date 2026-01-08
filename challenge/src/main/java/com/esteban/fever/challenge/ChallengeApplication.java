package com.esteban.fever.challenge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChallengeApplication {

	//EST: extends SpringBootServletInitializer (tomcat externo (prod))

	public static void main(String[] args) {
		SpringApplication.run(ChallengeApplication.class, args);
	}

}
