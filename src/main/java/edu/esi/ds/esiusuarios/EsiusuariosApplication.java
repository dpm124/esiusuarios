package edu.esi.ds.esiusuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EsiusuariosApplication {

	public static void main(String[] args) {
		SpringApplication.run(EsiusuariosApplication.class, args);
	}

}
