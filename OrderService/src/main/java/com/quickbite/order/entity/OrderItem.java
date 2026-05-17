package com.quickbite.order.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderItemId;

    private Long menuItemId;

    private String itemName;   //IMPORTANT (yehi missing tha)

    private BigDecimal priceAtOrder;

    private Integer quantity;

    private String customization;

    private String imageUrl;

    private Boolean isVeg;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    // Factory method (already used in your service)
    public static OrderItem fromCartItem(
            Order order,
            Long menuItemId,
            String itemName,
            BigDecimal price,
            Integer quantity,
            String customization,
            String imageUrl,
            Boolean isVeg
    ) {
        return OrderItem.builder()
                .order(order)
                .menuItemId(menuItemId)
                .itemName(itemName)
                .priceAtOrder(price)
                .quantity(quantity)
                .customization(customization)
                .imageUrl(imageUrl)
                .isVeg(isVeg)
                .build();
    }
}
