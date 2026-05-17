package com.quickbite.cart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents one line-item in a Cart.
 * Stores a PRICE SNAPSHOT at the time the item was added,
 * so menu price changes don't silently affect the cart total.
 */
@Entity
@Table(name = "cart_items", indexes = {
        @Index(name = "idx_cart_item_cart", columnList = "cart_id"),
        @Index(name = "idx_cart_item_menu", columnList = "menuItemId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    /** Reference to MenuItem in menu-service (cross-service ID) */
    @Column(nullable = false)
    private Long menuItemId;

    /** Snapshot of item name at time of add */
    @Column(nullable = false, length = 150)
    private String itemName;

    /** Snapshot of base price at time of add */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    /**
     * Snapshot of discounted price at time of add (null if no discount).
     * effectivePrice = discountedPrice if present, else basePrice.
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal discountedPrice;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    /** Optional customer notes e.g. "extra spicy, no onion" */
    @Column(length = 255)
    private String customization;

    /** Image URL snapshot for display in cart */
    @Column(length = 512)
    private String imageUrl;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVeg = true;

    // ── Computed ──────────────────────────────────────────────────────────────

    @Transient
    public BigDecimal getEffectivePrice() {
        return (discountedPrice != null && discountedPrice.compareTo(BigDecimal.ZERO) > 0)
                ? discountedPrice : basePrice;
    }

    @Transient
    public BigDecimal getLineTotal() {
        return getEffectivePrice().multiply(BigDecimal.valueOf(quantity));
    }
}