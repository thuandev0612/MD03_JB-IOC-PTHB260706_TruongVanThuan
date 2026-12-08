package com.example.jbiocpthb260706truongvanthuan.controllers;

import com.example.jbiocpthb260706truongvanthuan.models.dto.BuildingRequest;
import com.example.jbiocpthb260706truongvanthuan.models.entities.Building;
import com.example.jbiocpthb260706truongvanthuan.models.dto.ApiResponse;
import com.example.jbiocpthb260706truongvanthuan.models.services.BuildingService;
import com.example.jbiocpthb260706truongvanthuan.models.services.FileStorageService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {
    private final BuildingService buildingService;
    private final FileStorageService fileStorage;
    private final Validator validator;

    public BuildingController(BuildingService buildingService, FileStorageService fileStorage,
                              Validator validator) {
        this.buildingService = buildingService;
        this.fileStorage = fileStorage;
        this.validator = validator;
    }

    @GetMapping
    public ApiResponse<BuildingPage> findAll(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", defaultValue = "0") int page) {
        Page<Building> result = buildingService.findAll(name, page);
        BuildingPage data = new BuildingPage(result.getContent(), result.getNumber(),
                result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isLast());
        return ApiResponse.success("Lấy danh sách tòa nhà thành công.", data, 200);
    }

    @GetMapping("/{id}")
    public ApiResponse<Building> findById(@PathVariable("id") Long id) {
        return ApiResponse.success("Lấy thông tin tòa nhà thành công.", buildingService.findById(id), 200);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Building>> create(@Valid @RequestBody BuildingRequest request) {
        return created(buildingService.create(request));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Building>> createWithImage(
            @RequestPart("data") BuildingRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        String uploadedPath = file != null ? fileStorage.store(file) : null;
        try {
            BuildingRequest prepared = withDesign(request, uploadedPath != null ? uploadedPath : request.design());
            validate(prepared);
            return created(buildingService.create(prepared));
        } catch (RuntimeException exception) {
            fileStorage.deleteOwnedFile(uploadedPath);
            throw exception;
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Building> update(@PathVariable("id") Long id,
                                        @Valid @RequestBody BuildingRequest request) {
        Building updated = buildingService.update(id, request);
        return ApiResponse.success("Cập nhật tòa nhà thành công.", updated, 200);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Building> updateWithImage(
            @PathVariable("id") Long id,
            @RequestPart("data") BuildingRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        String oldDesign = buildingService.findById(id).getDesign();
        String uploadedPath = file != null ? fileStorage.store(file) : null;
        try {
            String design = uploadedPath != null ? uploadedPath : request.design();
            if (design == null || design.isBlank()) {
                design = oldDesign;
            }
            BuildingRequest prepared = withDesign(request, design);
            validate(prepared);
            Building updated = buildingService.update(id, prepared);
            return ApiResponse.success("Cập nhật tòa nhà thành công.", updated, 200);
        } catch (RuntimeException exception) {
            fileStorage.deleteOwnedFile(uploadedPath);
            throw exception;
        }
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Building> changeStatus(@PathVariable("id") Long id,
                                              @Valid @RequestBody StatusRequest request) {
        return ApiResponse.success("Thay đổi trạng thái thành công.",
                buildingService.changeStatus(id, request.status()), 200);
    }

    private ResponseEntity<ApiResponse<Building>> created(Building building) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm tòa nhà thành công.", building, 201));
    }

    private BuildingRequest withDesign(BuildingRequest request, String design) {
        return new BuildingRequest(request.buildingName(), request.buildingArea(), request.areaUnit(),
                request.startDate(), request.time(), request.timeUnit(), design, request.content(), request.status());
    }

    private void validate(BuildingRequest request) {
        Set<ConstraintViolation<BuildingRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    public record StatusRequest(
            @NotNull(message = "Trạng thái không được rỗng.")
            @Min(value = 0, message = "Trạng thái chỉ nhận 0, 1 hoặc 2.")
            @Max(value = 2, message = "Trạng thái chỉ nhận 0, 1 hoặc 2.") Short status) {
    }

    public record BuildingPage(List<Building> content, int page, int size,
                               long totalElements, int totalPages, boolean last) {
    }

}
