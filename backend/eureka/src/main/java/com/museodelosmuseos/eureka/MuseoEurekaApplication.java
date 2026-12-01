package com.museodelosmuseos.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

// Servidor Eureka: registro donde cada microservicio se anuncia al arrancar
@SpringBootApplication(exclude = {ValidationAutoConfiguration.class})
@EnableEurekaServer
public class MuseoEurekaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MuseoEurekaApplication.class, args);
    }
}
