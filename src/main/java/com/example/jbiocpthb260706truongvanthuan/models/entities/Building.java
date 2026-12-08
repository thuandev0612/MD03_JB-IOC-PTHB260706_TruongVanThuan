package com.example.jbiocpthb260706truongvanthuan.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.time.LocalDate;

@Entity
@Table(name = "buildings", uniqueConstraints = {
        @UniqueConstraint(name = "uk_buildings_building_name", columnNames = "building_name")
})
@Getter
@Setter
@NoArgsConstructor
@Check(constraints = "status IN (0, 1, 2)")
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "building_name", nullable = false, length = 100)
    private String buildingName;

    @Column(name = "building_area", nullable = false, columnDefinition = "DOUBLE PRECISION")
    private Double buildingArea;

    @Column(name = "area_unit", nullable = false, length = 10)
    private String areaUnit;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "time", nullable = false)
    private Integer time;

    @Column(name = "time_unit", nullable = false, length = 10)
    private String timeUnit;

    @Column(name = "design", nullable = false, length = 255)
    private String design;

    @Column(name = "content", nullable = false, length = 255)
    private String content;

    @Column(name = "status", nullable = false, columnDefinition = "SMALLINT DEFAULT 1")
    private Short status = 1;
}
