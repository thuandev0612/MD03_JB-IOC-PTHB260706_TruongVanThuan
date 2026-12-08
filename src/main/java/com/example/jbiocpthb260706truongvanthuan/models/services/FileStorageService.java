package com.example.jbiocpthb260706truongvanthuan.models.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path getRoot() {
        return root;
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn một ảnh không rỗng.");
        }
        String extension = imageExtension(file);
        String filename = UUID.randomUUID() + "." + extension;
        Path target = root.resolve(filename);
        try {
            Files.createDirectories(root);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target);
            }
            return "/uploads/" + filename;
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // Giữ nguyên lỗi ghi file ban đầu.
            }
            throw new IllegalStateException("Không thể lưu ảnh thiết kế.", exception);
        }
    }

    private String imageExtension(MultipartFile file) {
        try (InputStream input = file.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw new IllegalArgumentException("File thiết kế phải là ảnh PNG, JPEG hoặc GIF.");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("File thiết kế phải là ảnh PNG, JPEG hoặc GIF.");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String extension = switch (format) {
                    case "jpeg", "jpg" -> "jpg";
                    case "png" -> "png";
                    case "gif" -> "gif";
                    default -> throw new IllegalArgumentException("Chỉ hỗ trợ ảnh PNG, JPEG và GIF.");
                };
                if (reader.read(0) == null) {
                    throw new IllegalArgumentException("Ảnh thiết kế không hợp lệ.");
                }
                return extension;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("Không đọc được ảnh thiết kế.", exception);
        }
    }

    // Chỉ xóa file do ứng dụng tạo, không xóa đường dẫn tùy ý từ request.
    public void deleteOwnedFile(String publicPath) {
        if (publicPath == null || !publicPath.startsWith("/uploads/")) {
            return;
        }
        String filename = publicPath.substring("/uploads/".length());
        if (!filename.matches("[0-9a-fA-F-]{36}\\.(png|jpg|gif)")) {
            return;
        }
        Path target = root.resolve(filename).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Không biến một cập nhật đã thành công thành lỗi vì dọn file cũ thất bại.
        }
    }
}
