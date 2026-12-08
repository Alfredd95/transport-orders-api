package com.example.demo.service;

import com.example.demo.exception.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path uploadDir = Paths.get("uploads");

    public FileStorageService() throws IOException {
        Files.createDirectories(uploadDir);
    }

    public String storePdf(MultipartFile file) {
        if (file == null || file.isEmpty() || !"application/pdf".equals(file.getContentType())) {
            throw new BusinessRuleException("El archivo debe ser un PDF válido.");
        }
        return saveFile(file);
    }

    public String storeImage(MultipartFile file) {
        List<String> allowedTypes = List.of("image/png", "image/jpeg", "image/jpg");
        if (file == null || file.isEmpty() || !allowedTypes.contains(file.getContentType())) {
            throw new BusinessRuleException("La imagen debe ser formato .png o .jpg.");
        }
        return saveFile(file);
    }

    private String saveFile(MultipartFile file) {
        try {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path target = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error al almacenar el archivo", e);
        }
    }
}
