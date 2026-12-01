package com.museodelosmuseos.pedidos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.museodelosmuseos.pedidos.model.NotificacionModel;

public interface NotificacionRepository extends JpaRepository<NotificacionModel, Long> {

    List<NotificacionModel> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}


