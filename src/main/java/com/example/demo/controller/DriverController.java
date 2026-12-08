package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DriverController {
    private final DriverService driverService;

    @PostMapping
    @Operation(summary = "Crear un conductor")
    public ResponseEntity<DriverResponseDTO> create(@Valid @RequestBody DriverRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driverService.createDriver(dto));
    }

    @GetMapping("/active")
    @Operation(summary = "Listar todos los conductores activos")
    public ResponseEntity<List<DriverResponseDTO>> listActive() {
        return ResponseEntity.ok(driverService.listActiveDrivers());
    }
}
