package com.sarafaraj.codemetrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CodemetricsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodemetricsApplication.class, args);
	}

}
