package com.example.smart_staffer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
public class SmartStafferApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartStafferApplication.class, args);
	}

}
