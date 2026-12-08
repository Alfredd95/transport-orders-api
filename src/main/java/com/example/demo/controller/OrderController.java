package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.model.OrderStatus;
import com.example.demo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Crear una nueva orden de transporte")
    public ResponseEntity<OrderResponseDTO> create(@Valid @RequestBody OrderRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(dto));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cambiar el estado de la orden")
    public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable UUID id, @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden por ID")
    public ResponseEntity<OrderResponseDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping
    @Operation(summary = "Listar órdenes con filtros opcionales")
    public ResponseEntity<List<OrderResponseDTO>> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        return ResponseEntity.ok(orderService.listOrders(status, date, origin, destination));
    }

    @PostMapping(value = "/{id}/assign", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Asignar conductor activo y adjuntar PDF e imagen (.png/.jpg)")
    public ResponseEntity<OrderResponseDTO> assignDriver(
            @PathVariable UUID id,
            @RequestParam UUID driverId,
            @RequestPart(required = false) MultipartFile pdf,
            @RequestPart(required = false) MultipartFile image) {
        return ResponseEntity.ok(orderService.assignDriverAndFiles(id, driverId, pdf, image));
    }
}
