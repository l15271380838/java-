package com.javashopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class JavashoppingapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(JavashoppingapiApplication.class, args);
	}

}
