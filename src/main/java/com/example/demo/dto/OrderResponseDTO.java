package com.example.demo.dto;

import com.example.demo.model.OrderStatus;
import com.example.demo.model.TransportOrder;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class OrderResponseDTO {
    private UUID id;
    private OrderStatus status;
    private String origin;
    private String destination;
    private UUID driverId;
    private String driverName;
    private String pdfFilePath;
    private String imageFilePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderResponseDTO fromEntity(TransportOrder order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .status(order.getStatus())
                .origin(order.getOrigin())
                .destination(order.getDestination())
                .driverId(order.getDriver() != null ? order.getDriver().getId() : null)
                .driverName(order.getDriver() != null ? order.getDriver().getName() : null)
                .pdfFilePath(order.getPdfFilePath())
                .imageFilePath(order.getImageFilePath())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
