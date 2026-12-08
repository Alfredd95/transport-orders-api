package com.example.demo.dto;

import com.example.demo.model.Driver;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class DriverResponseDTO {
    private UUID id;
    private String name;
    private String licenseNumber;
    private boolean active;

    public static DriverResponseDTO fromEntity(Driver driver) {
        return DriverResponseDTO.builder()
                .id(driver.getId())
                .name(driver.getName())
                .licenseNumber(driver.getLicenseNumber())
                .active(driver.isActive())
                .build();
    }
}
