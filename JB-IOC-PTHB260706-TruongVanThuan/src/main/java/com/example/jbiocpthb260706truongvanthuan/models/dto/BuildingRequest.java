package com.example.jbiocpthb260706truongvanthuan.models.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BuildingRequest(
        @NotBlank(message = "Tên tòa nhà không được để trống")
        @Size(max = 100, message = "Tên tòa nhà tối đa 100 ký tự")
        String buildingName,

        @NotNull(message = "Diện tích xây dựng không được để trống")
        Double buildingArea,

        @NotBlank(message = "Đơn vị diện tích không được để trống")
        @Size(max = 10, message = "Đơn vị diện tích tối đa 10 ký tự")
        String areaUnit,

        @NotNull(message = "Ngày khởi công không được để trống")
        LocalDate startDate,

        @NotNull(message = "Thời gian xây dựng không được để trống")
        Integer time,

        @NotBlank(message = "Đơn vị thời gian không được để trống")
        @Size(max = 10, message = "Đơn vị thời gian tối đa 10 ký tự")
        String timeUnit,

        @NotBlank(message = "Đường dẫn bản thiết kế không được để trống")
        @Size(max = 255, message = "Đường dẫn bản thiết kế tối đa 255 ký tự")
        String design,

        @NotBlank(message = "Nội dung xây dựng không được để trống")
        @Size(max = 255, message = "Nội dung xây dựng tối đa 255 ký tự")
        String content,

        @Min(value = 0, message = "Trạng thái chỉ được nhận giá trị 0, 1 hoặc 2")
        @Max(value = 2, message = "Trạng thái chỉ được nhận giá trị 0, 1 hoặc 2")
        Short status
) {
}
