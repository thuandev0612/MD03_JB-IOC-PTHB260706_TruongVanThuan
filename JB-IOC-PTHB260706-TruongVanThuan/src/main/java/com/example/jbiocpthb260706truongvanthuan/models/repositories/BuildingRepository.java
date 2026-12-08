package com.example.jbiocpthb260706truongvanthuan.models.repositories;

import com.example.jbiocpthb260706truongvanthuan.models.entities.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    boolean existsByBuildingNameIgnoreCase(String buildingName);

    boolean existsByBuildingNameIgnoreCaseAndIdNot(String buildingName, Long id);

    Page<Building> findByBuildingNameContainingIgnoreCase(String buildingName, Pageable pageable);
}
