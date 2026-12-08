package com.example.jbiocpthb260706truongvanthuan.models.services;

import com.example.jbiocpthb260706truongvanthuan.models.dto.BuildingRequest;
import com.example.jbiocpthb260706truongvanthuan.exceptions.BuildingConflictException;
import com.example.jbiocpthb260706truongvanthuan.exceptions.BuildingNotFoundException;
import com.example.jbiocpthb260706truongvanthuan.exceptions.InvalidBuildingStateException;
import com.example.jbiocpthb260706truongvanthuan.models.entities.Building;
import com.example.jbiocpthb260706truongvanthuan.models.repositories.BuildingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BuildingService {

    private final BuildingRepository buildingRepository;

    public BuildingService(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    public Page<Building> findAll(String name, int page) {
        if (page < 0) {
            throw new IllegalArgumentException("Số trang phải lớn hơn hoặc bằng 0");
        }
        Pageable pageable = PageRequest.of(page, 5, Sort.by("id").ascending());
        String keyword = name == null ? "" : name.trim();

        if (!keyword.isEmpty()) {
            return buildingRepository.findByBuildingNameContainingIgnoreCase(keyword, pageable);
        }
        return buildingRepository.findAll(pageable);
    }

    public Building findById(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new BuildingNotFoundException("Không tìm thấy tòa nhà có mã " + id));
    }

    @Transactional
    public Building create(BuildingRequest request) {
        String name = request.buildingName().trim();
        if (buildingRepository.existsByBuildingNameIgnoreCase(name)) {
            throw new BuildingConflictException("Tên tòa nhà đã tồn tại");
        }
        validateStatus(request.status());

        Building building = new Building();
        copyFields(request, building);
        building.setStatus(request.status() == null ? (short) 1 : request.status());
        return buildingRepository.saveAndFlush(building);
    }

    @Transactional
    public Building update(Long id, BuildingRequest request) {
        Building building = findById(id);
        String name = request.buildingName().trim();
        if (buildingRepository.existsByBuildingNameIgnoreCaseAndIdNot(name, id)) {
            throw new BuildingConflictException("Tên tòa nhà đã tồn tại ở một tòa nhà khác");
        }
        validateStatus(request.status());
        if (building.getStatus() == 2 && request.status() != null && request.status() != 2) {
            throw new InvalidBuildingStateException("Tòa nhà đã hoàn thành, không được thay đổi trạng thái");
        }

        copyFields(request, building);
        if (request.status() != null) {
            building.setStatus(request.status());
        }
        return buildingRepository.saveAndFlush(building);
    }

    @Transactional
    public Building changeStatus(Long id, Short status) {
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái không được để trống");
        }
        validateStatus(status);
        Building building = findById(id);
        if (building.getStatus() == 2) {
            throw new InvalidBuildingStateException("Tòa nhà đã hoàn thành, không được thay đổi trạng thái");
        }
        building.setStatus(status);
        return buildingRepository.saveAndFlush(building);
    }

    private void copyFields(BuildingRequest request, Building building) {
        building.setBuildingName(request.buildingName().trim());
        building.setBuildingArea(request.buildingArea());
        building.setAreaUnit(request.areaUnit().trim());
        building.setStartDate(request.startDate());
        building.setTime(request.time());
        building.setTimeUnit(request.timeUnit().trim());
        building.setDesign(request.design().trim());
        building.setContent(request.content().trim());
    }

    private void validateStatus(Short status) {
        if (status != null && (status < 0 || status > 2)) {
            throw new IllegalArgumentException("Trạng thái chỉ được nhận giá trị 0, 1 hoặc 2");
        }
    }
}
