package com.ecommerce.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

// @SpringBootApplication marks this as a Spring Boot app.
// @EnableEurekaServer turns this app into a Eureka discovery server.
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

	// main method: entry point of the Java application
	public static void main(String[] args) {
		// This starts the Spring Boot application,
		// which will start an embedded Tomcat server and expose Eureka UI
		SpringApplication.run(EurekaServerApplication.class, args);
	}
}
