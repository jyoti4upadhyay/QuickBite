package com.quickbite.cart.repository;

import com.quickbite.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);

    List<Cart> findByRestaurantId(Long restaurantId);

    void deleteByCustomerId(Long customerId);

    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.customerId = :customerId")
    Optional<Cart> findByCustomerIdWithItems(@Param("customerId") Long customerId);

    @Query("SELECT COUNT(c) FROM Cart c WHERE c.restaurantId = :restaurantId")
    long countByRestaurantId(@Param("restaurantId") Long restaurantId);
}
