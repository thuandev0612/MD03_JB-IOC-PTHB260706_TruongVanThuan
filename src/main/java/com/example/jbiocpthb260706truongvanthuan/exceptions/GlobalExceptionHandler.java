package com.example.jbiocpthb260706truongvanthuan.exceptions;

import com.example.jbiocpthb260706truongvanthuan.models.dto.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return failure(HttpStatus.BAD_REQUEST, "Dữ liệu nhập không hợp lệ.", errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> constraintValidation(ConstraintViolationException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(error ->
                errors.putIfAbsent(error.getPropertyPath().toString(), error.getMessage()));
        return failure(HttpStatus.BAD_REQUEST, "Dữ liệu nhập không hợp lệ.", errors);
    }

    @ExceptionHandler(BuildingNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> notFound(BuildingNotFoundException exception) {
        return failure(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of("detail", exception.getMessage()));
    }

    @ExceptionHandler({BuildingConflictException.class, InvalidBuildingStateException.class})
    public ResponseEntity<ApiResponse<Void>> conflict(RuntimeException exception) {
        return failure(HttpStatus.CONFLICT, exception.getMessage(), Map.of("detail", exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> dataIntegrity(DataIntegrityViolationException exception) {
        return failure(HttpStatus.CONFLICT, "Dữ liệu vi phạm ràng buộc của database.",
                Map.of("detail", "Kiểm tra tên tòa nhà trùng, các trường bắt buộc và độ dài dữ liệu."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> badArgument(IllegalArgumentException exception) {
        return failure(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of("detail", exception.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, MissingServletRequestPartException.class,
            HandlerMethodValidationException.class})
    public ResponseEntity<ApiResponse<Void>> malformedRequest(Exception exception) {
        return failure(HttpStatus.BAD_REQUEST, "Request không hợp lệ.",
                Map.of("detail", "Kiểm tra JSON, kiểu dữ liệu, ngày yyyy-MM-dd và phần data/file khi upload."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> uploadTooLarge(MaxUploadSizeExceededException exception) {
        return failure(HttpStatus.PAYLOAD_TOO_LARGE, "Ảnh upload vượt quá dung lượng cho phép.",
                Map.of("file", "Vui lòng chọn ảnh không quá 5 MB."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> unsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return failure(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content-Type không được hỗ trợ.",
                Map.of("detail", "Dùng application/json; khi upload dùng multipart/form-data và data là application/json."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> unsupportedMethod(HttpRequestMethodNotSupportedException exception) {
        return failure(HttpStatus.METHOD_NOT_ALLOWED, "Phương thức HTTP không được hỗ trợ.",
                Map.of("detail", "Kiểm tra phương thức GET, POST, PUT hoặc PATCH của endpoint."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> resourceNotFound(NoResourceFoundException exception) {
        return failure(HttpStatus.NOT_FOUND, "Không tìm thấy đường dẫn hoặc ảnh.",
                Map.of("detail", "Kiểm tra lại URL."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> unexpected(Exception exception) {
        log.error("Lỗi xử lý request", exception);
        return failure(HttpStatus.INTERNAL_SERVER_ERROR, "Có lỗi xử lý trên server.",
                Map.of("detail", "Vui lòng kiểm tra log server."));
    }

    private ResponseEntity<ApiResponse<Void>> failure(HttpStatus status, String message, Object errors) {
        return ResponseEntity.status(status).body(ApiResponse.failure(message, errors, status.value()));
    }
}
