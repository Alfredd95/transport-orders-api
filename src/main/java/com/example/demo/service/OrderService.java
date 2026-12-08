package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.exception.*;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final TransportOrderRepository orderRepository;
    private final DriverRepository driverRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO dto) {
        log.info("Creando nueva orden de {} hacia {}", dto.getOrigin(), dto.getDestination());
        TransportOrder order = TransportOrder.builder()
                .origin(dto.getOrigin())
                .destination(dto.getDestination())
                .status(OrderStatus.CREATED)
                .build();
        return OrderResponseDTO.fromEntity(orderRepository.save(order));
    }

    @Transactional
    public OrderResponseDTO updateStatus(UUID id, OrderStatus newStatus) {
        TransportOrder order = findOrderOrThrow(id);
        if (!order.getStatus().canTransitionTo(newStatus)) {
            log.warn("Transición inválida de {} a {} en orden {}", order.getStatus(), newStatus, id);
            throw new BusinessRuleException("Transición de estado inválida de " + order.getStatus() + " a " + newStatus);
        }
        order.setStatus(newStatus);
        return OrderResponseDTO.fromEntity(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(UUID id) {
        return OrderResponseDTO.fromEntity(findOrderOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> listOrders(OrderStatus status, LocalDate date, String origin, String destination) {
        return orderRepository.findWithFilters(status, date, origin, destination)
                .stream().map(OrderResponseDTO::fromEntity).toList();
    }

    @Transactional
    public OrderResponseDTO assignDriverAndFiles(UUID orderId, UUID driverId, MultipartFile pdf, MultipartFile image) {
        TransportOrder order = findOrderOrThrow(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessRuleException("Solo se puede asignar conductor a órdenes en estado CREATED.");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado con ID: " + driverId));

        if (!driver.isActive()) {
            throw new BusinessRuleException("No se puede asignar un conductor inactivo.");
        }

        if (pdf != null && !pdf.isEmpty()) {
            order.setPdfFilePath(fileStorageService.storePdf(pdf));
        }
        if (image != null && !image.isEmpty()) {
            order.setImageFilePath(fileStorageService.storeImage(image));
        }

        order.setDriver(driver);
        log.info("Conductor {} asignado a orden {}", driverId, orderId);
        return OrderResponseDTO.fromEntity(orderRepository.save(order));
    }

    private TransportOrder findOrderOrThrow(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));
    }
}
