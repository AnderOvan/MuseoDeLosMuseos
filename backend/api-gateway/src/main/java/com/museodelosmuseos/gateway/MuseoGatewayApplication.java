package com.museodelosmuseos.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// API Gateway: recibe todas las peticiones de la app en el puerto 8080
// y las reenvia al microservicio correcto (rutas en application.yml)
@SpringBootApplication
public class MuseoGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(MuseoGatewayApplication.class, args);
    }
}
