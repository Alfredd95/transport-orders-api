package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.model.Driver;
import com.example.demo.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {
    private final DriverRepository driverRepository;

    @Transactional
    public DriverResponseDTO createDriver(DriverRequestDTO dto) {
        Driver driver = Driver.builder()
                .name(dto.getName())
                .licenseNumber(dto.getLicenseNumber())
                .active(dto.isActive())
                .build();
        return DriverResponseDTO.fromEntity(driverRepository.save(driver));
    }

    @Transactional(readOnly = true)
    public List<DriverResponseDTO> listActiveDrivers() {
        return driverRepository.findByActiveTrue()
                .stream().map(DriverResponseDTO::fromEntity).toList();
    }
}
