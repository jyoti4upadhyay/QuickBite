package com.quickbite.order.repository;

import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // ── Customer queries ──────────────────────────────────────────────────────

    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);

    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    List<Order> findByCustomerIdAndOrderStatusOrderByOrderDateDesc(
            Long customerId, OrderStatus status);

    // ── Restaurant queries ────────────────────────────────────────────────────

    List<Order> findByRestaurantIdOrderByOrderDateDesc(Long restaurantId);

    Page<Order> findByRestaurantId(Long restaurantId, Pageable pageable);

    List<Order> findByRestaurantIdAndOrderStatusOrderByOrderDateAsc(
            Long restaurantId, OrderStatus status);

    // ── Delivery Agent queries ────────────────────────────────────────────────

    List<Order> findByDeliveryAgentIdOrderByOrderDateDesc(Long deliveryAgentId);

    List<Order> findByDeliveryAgentIdAndOrderStatus(Long deliveryAgentId, OrderStatus status);

    // ── Status queries ────────────────────────────────────────────────────────

    List<Order> findByOrderStatusOrderByOrderDateAsc(OrderStatus status);

    Page<Order> findByOrderStatus(OrderStatus status, Pageable pageable);

    // ── Active orders (not terminal states) ──────────────────────────────────

    @Query("SELECT o FROM Order o WHERE o.customerId = :customerId " +
            "AND o.orderStatus NOT IN ('DELIVERED', 'CANCELLED') " +
            "ORDER BY o.orderDate DESC")
    List<Order> findActiveOrdersByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT o FROM Order o WHERE o.restaurantId = :restaurantId " +
            "AND o.orderStatus NOT IN ('DELIVERED', 'CANCELLED') " +
            "ORDER BY o.orderDate ASC")
    List<Order> findActiveOrdersByRestaurant(@Param("restaurantId") Long restaurantId);

    // ── Fetch with items eagerly ──────────────────────────────────────────────

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderItems " +
            "WHERE o.orderId = :orderId")
    Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);

    // ── Date range ────────────────────────────────────────────────────────────

    List<Order> findByOrderDateBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT o FROM Order o WHERE o.restaurantId = :restaurantId " +
            "AND o.orderDate BETWEEN :from AND :to " +
            "AND o.orderStatus = 'DELIVERED'")
    List<Order> findDeliveredOrdersByRestaurantAndDateRange(
            @Param("restaurantId") Long restaurantId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    // ── Analytics / counts ────────────────────────────────────────────────────

    long countByRestaurantId(Long restaurantId);

    long countByCustomerId(Long customerId);

    long countByOrderStatus(OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.restaurantId = :restaurantId " +
            "AND o.orderStatus = 'DELIVERED'")
    long countDeliveredByRestaurant(@Param("restaurantId") Long restaurantId);

    @Query("SELECT SUM(o.finalAmount) FROM Order o WHERE o.restaurantId = :restaurantId " +
            "AND o.orderStatus = 'DELIVERED'")
    Double sumRevenueByRestaurant(@Param("restaurantId") Long restaurantId);

    // ── Unassigned confirmed orders (for agent assignment) ────────────────────

    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'CONFIRMED' " +
            "AND o.deliveryAgentId IS NULL ORDER BY o.confirmedAt ASC")
    List<Order> findUnassignedConfirmedOrders();
}