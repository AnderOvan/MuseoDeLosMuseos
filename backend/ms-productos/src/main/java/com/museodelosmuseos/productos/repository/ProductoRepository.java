package com.museodelosmuseos.productos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.museodelosmuseos.productos.model.ProductoModel;

public interface ProductoRepository extends JpaRepository<ProductoModel, String> {

    List<ProductoModel> findByCategoriaIgnoreCase(String categoria);
}


