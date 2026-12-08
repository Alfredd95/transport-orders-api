package com.example.demo.repository;

import com.example.demo.model.OrderStatus;
import com.example.demo.model.TransportOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransportOrderRepository extends JpaRepository<TransportOrder, UUID> {
    @Query("SELECT o FROM TransportOrder o WHERE " +
            "(:status IS NULL OR o.status = :status) AND " +
            "(:origin IS NULL OR LOWER(o.origin) LIKE LOWER(CONCAT('%', :origin, '%'))) AND " +
            "(:destination IS NULL OR LOWER(o.destination) LIKE LOWER(CONCAT('%', :destination, '%'))) AND " +
            "(CAST(:date AS date) IS NULL OR CAST(o.createdAt AS date) = :date)")
    List<TransportOrder> findWithFilters(
            @Param("status") OrderStatus status,
            @Param("date") LocalDate date,
            @Param("origin") String origin,
            @Param("destination") String destination
    );
}
