package com.ecommerce.user_service; // Package = folder structure for this class

// These imports bring in Spring Boot annotations and classes we need
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
/**
 * This is the MAIN class of your User Service.
 * When you run this class, it starts the whole Spring Boot application.
 */

// @SpringBootApplication = combination of:
//   @Configuration (this class can define beans)
//   @EnableAutoConfiguration (Spring configures things automatically based on dependencies)
//   @ComponentScan (Spring looks for components in this package and subpackages)

// This annotation tells Spring Cloud that this service should register with Eureka Server.
@EnableDiscoveryClient

// This annotation switches Spring's HTTP session handling to use Redis instead of in-memory.
@EnableRedisHttpSession
@SpringBootApplication
@ComponentScan("com.ecommerce.user_service")

@EnableJpaRepositories("com.ecommerce.user_service.repository")
@EntityScan("com.ecommerce.user_service.entity")
public class UserServiceApplication {

	// The 'main' method is the entry point of the Java application.
	public static void main(String[] args) {
		// SpringApplication.run(...) boots the Spring context and starts the embedded server (Tomcat by default).
		SpringApplication.run(UserServiceApplication.class, args);
		System.out.println("✅ User Service started on port 8081 and registered to Eureka");
	}
}
