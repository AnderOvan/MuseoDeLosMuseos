package com.museodelosmuseos.usuarios.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.museodelosmuseos.usuarios.model.Rol;
import com.museodelosmuseos.usuarios.model.UsuarioModel;
import com.museodelosmuseos.usuarios.repository.UsuarioRepository;

/** Crea el administrador y la investigadora de prueba al arrancar ms-usuarios. Nunca duplica. */
@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DataLoader(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("Administrador", "99999999-9", "admin@museo.cl", "Admin123", Rol.ADMINISTRADOR);
        crearSiNoExiste("Investigadora Museo", "88888888-8", "investigador@museo.cl", "Invest123", Rol.INVESTIGADOR);
    }

    private void crearSiNoExiste(String nombre, String rut, String correo, String clave, Rol rol) {
        if (usuarios.existsByCorreo(correo)) {
            return;
        }
        UsuarioModel u = new UsuarioModel();
        u.setNombre(nombre);
        u.setRut(rut);
        u.setCorreo(correo);
        u.setClave(encoder.encode(clave));
        u.setDespacho("Santiago, Chile");
        u.setRol(rol);
        usuarios.save(u);
    }
}
