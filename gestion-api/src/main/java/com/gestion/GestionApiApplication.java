package com.gestion;

import com.gestion.repository.AgentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionApiApplication.class, args);
	}

	@Bean
	CommandLineRunner test(AgentRepository agentRepository) {
		return args -> {
			System.out.println("Nombre d'agents : " + agentRepository.count());
		};
	}
}