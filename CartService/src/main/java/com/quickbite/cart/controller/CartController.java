package com.quickbite.cart.controller;

import com.quickbite.cart.dto.request.AddItemRequest;
import com.quickbite.cart.dto.request.ApplyPromoRequest;
import com.quickbite.cart.dto.request.UpdateQuantityRequest;
import com.quickbite.cart.dto.response.ApiResponse;
import com.quickbite.cart.dto.response.CartResponse;
import com.quickbite.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    private final CartService cartService;

    @GetMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCartByCustomer(customerId)));
    }

    @PostMapping("/{customerId}/items")
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @PathVariable Long customerId,
            @Valid @RequestBody AddItemRequest request) {

        CartResponse response = cartService.addItem(customerId, request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", response));
    }

    @DeleteMapping("/{customerId}/items/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @PathVariable Long customerId,
            @PathVariable Long cartItemId) {

        CartResponse response = cartService.removeItem(customerId, cartItemId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", response));
    }

    @PatchMapping("/{customerId}/items/{cartItemId}/quantity")
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal")
    public ResponseEntity<ApiResponse<CartResponse>> updateQuantity(
            @PathVariable Long customerId,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateQuantityRequest request) {

        CartResponse response = cartService.updateQuantity(customerId, cartItemId, request);
        return ResponseEntity.ok(ApiResponse.success("Quantity updated", response));
    }

    @DeleteMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<Void>> clearCart(@PathVariable Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }

    @PostMapping("/{customerId}/promo")
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal")
    public ResponseEntity<ApiResponse<CartResponse>> applyPromo(
            @PathVariable Long customerId,
            @Valid @RequestBody ApplyPromoRequest request) {

        CartResponse response = cartService.applyPromoCode(customerId, request);
        return ResponseEntity.ok(ApiResponse.success("Promo code applied", response));
    }

    @DeleteMapping("/{customerId}/promo")
    @PreAuthorize("hasRole('CUSTOMER') and #customerId == authentication.principal")
    public ResponseEntity<ApiResponse<CartResponse>> removePromo(@PathVariable Long customerId) {
        CartResponse response = cartService.removePromoCode(customerId);
        return ResponseEntity.ok(ApiResponse.success("Promo code removed", response));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CartResponse>>> getAllCarts() {
        return ResponseEntity.ok(ApiResponse.success(cartService.getAllCarts()));
    }
}