package com.project.ega_project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class EgaProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(EgaProjectApplication.class, args);
	}

}
