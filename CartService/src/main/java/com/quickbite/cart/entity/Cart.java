package com.quickbite.cart.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * One active Cart per Customer at any time.
 * A Cart is always tied to a SINGLE restaurant —
 * adding items from a different restaurant clears the existing cart.
 */
@Entity
@Table(name = "carts", indexes = {
        @Index(name = "idx_cart_customer", columnList = "customerId", unique = true),
        @Index(name = "idx_cart_restaurant", columnList = "restaurantId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "items")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    /** One cart per customer — enforced at DB level */
    @Column(nullable = false, unique = true)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    /** Applied promo code (null if none) */
    @Column(length = 50)
    private String promoCode;

    /** Discount amount in currency units */
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** Subtotal before discount */
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal subTotal = BigDecimal.ZERO;

    /** Final total = subTotal - discountAmount */
    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── Helpers ──────────────────────────────────────────────────────────────

    public void recalculateTotals() {
        this.subTotal = items.stream()
                .map(i -> i.getEffectivePrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalPrice = subTotal.subtract(discountAmount).max(BigDecimal.ZERO);
    }

    public void clearItems() {
        this.items.clear();
        this.promoCode = null;
        this.discountAmount = BigDecimal.ZERO;
        this.subTotal = BigDecimal.ZERO;
        this.totalPrice = BigDecimal.ZERO;
    }
}