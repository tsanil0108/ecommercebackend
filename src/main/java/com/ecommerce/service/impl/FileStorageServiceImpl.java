package com.ecommerce.service.impl;

import com.ecommerce.exception.FileStorageException;
import com.ecommerce.service.FileStorageService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB, keep in sync with application.yml

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Value("${app.upload-base-url}")
    private String uploadBaseUrl;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new FileStorageException("Could not create upload directory: " + uploadPath, e);
        }
    }

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Cannot upload an empty file");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new FileStorageException("File exceeds the 5MB size limit: " + file.getOriginalFilename());
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        String extension = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new FileStorageException(
                    "Unsupported image type '" + extension + "'. Allowed: " + ALLOWED_EXTENSIONS);
        }

        String storedFileName = UUID.randomUUID() + "." + extension.toLowerCase();

        try {
            if (originalName.contains("..")) {
                throw new FileStorageException("Invalid file path: " + originalName);
            }
            Path targetPath = uploadPath.resolve(storedFileName).normalize();
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file: " + originalName, e);
        }

        return uploadBaseUrl + "/" + storedFileName;
    }

    @Override
    public List<String> storeAll(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new FileStorageException("No files were provided");
        }
        if (files.size() > 10) {
            throw new FileStorageException("A product can have at most 10 images");
        }
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(store(file));
        }
        return urls;
    }

    @Override
    public void delete(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith(uploadBaseUrl)) {
            return;
        }
        String fileName = fileUrl.substring(uploadBaseUrl.length()).replaceFirst("^/", "");
        try {
            Files.deleteIfExists(uploadPath.resolve(fileName).normalize());
        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file: " + fileName, e);
        }
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new FileStorageException("File must have a valid extension: " + fileName);
        }
        return fileName.substring(dotIndex + 1);
    }
}