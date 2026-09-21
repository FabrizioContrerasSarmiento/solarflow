package com.solarflow.backend;

import com.solarflow.backend.config.DotenvLoader;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.TimeZone;

@SpringBootApplication
@EnableAsync
public class BackendApplication {

	@PostConstruct
	public void init() {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}

	public static void main(String[] args) {
		DotenvLoader.loadEnv();
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication app = new SpringApplication(BackendApplication.class);
		app.addInitializers((ConfigurableApplicationContext context) -> {
			DotenvLoader.injectIntoEnvironment(context.getEnvironment());
		});
		app.run(args);
	}

}
