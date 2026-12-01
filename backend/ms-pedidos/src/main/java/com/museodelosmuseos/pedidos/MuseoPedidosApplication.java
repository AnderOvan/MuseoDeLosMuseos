package com.museodelosmuseos.pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// @EnableFeignClients activa los clientes OpenFeign (UsuarioClient -> ms-usuarios)
@SpringBootApplication
@EnableFeignClients
public class MuseoPedidosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MuseoPedidosApplication.class, args);
    }
}
