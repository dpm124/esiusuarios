package edu.esi.ds.esiusuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "esi.edu.ds.esiusuarios")
@ComponentScan(
	basePackages = "esi.edu.ds.esiusuarios",
	excludeFilters = @ComponentScan.Filter(
		type = FilterType.ASSIGNABLE_TYPE,
		classes = esi.edu.ds.esiusuarios.EsiusuariosApplication.class
	)
)
@EntityScan(basePackages = "esi.edu.ds.esiusuarios.model")
@EnableJpaRepositories(basePackages = "esi.edu.ds.esiusuarios.dao")
public class EsiusuariosApplication {

	public static void main(String[] args) {
		SpringApplication.run(EsiusuariosApplication.class, args);
	}

}
