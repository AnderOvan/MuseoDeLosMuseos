package com.museodelosmuseos.museos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.museodelosmuseos.museos.model.MuseoModel;

public interface MuseoRepository extends JpaRepository<MuseoModel, String> {

    List<MuseoModel> findByCategoriaIgnoreCase(String categoria);
}


