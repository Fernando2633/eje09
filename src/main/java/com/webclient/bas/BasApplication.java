package com.webclient.bas;

import com.webclient.bas.config.DatabaseEnvironmentConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BasApplication {

	public static void main(String[] args) {
		DatabaseEnvironmentConfigurator.configure();
		SpringApplication.run(BasApplication.class, args);
	}

}
