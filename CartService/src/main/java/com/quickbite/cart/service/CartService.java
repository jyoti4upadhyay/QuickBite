package com.quickbite.cart.service;

import com.quickbite.cart.dto.request.AddItemRequest;
import com.quickbite.cart.dto.request.ApplyPromoRequest;
import com.quickbite.cart.dto.request.UpdateQuantityRequest;
import com.quickbite.cart.dto.response.CartResponse;
import com.quickbite.cart.entity.Cart;

import java.util.List;

public interface CartService {

    /** Get or create a cart for the given customer */
    CartResponse getCartByCustomer(Long customerId);

    /** Add an item to the cart — clears cart if different restaurant */
    CartResponse addItem(Long customerId, AddItemRequest request);

    /** Remove a specific cart item */
    CartResponse removeItem(Long customerId, Long cartItemId);

    /** Update quantity of a cart item (0 = remove) */
    CartResponse updateQuantity(Long customerId, Long cartItemId, UpdateQuantityRequest request);

    /** Empty the cart completely */
    void clearCart(Long customerId);

    /** Apply a promo code discount */
    CartResponse applyPromoCode(Long customerId, ApplyPromoRequest request);

    /** Remove applied promo code */
    CartResponse removePromoCode(Long customerId);

    /** Admin: view all carts */
    List<CartResponse> getAllCarts();

    /**
     * Internal method — called by Order-Service via Feign.
     * Returns the raw Cart entity for order snapshot creation,
     * then clears it.
     */
    Cart getAndClearCartForCheckout(Long customerId);
}