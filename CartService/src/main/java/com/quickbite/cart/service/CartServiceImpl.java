package com.quickbite.cart.service;

import com.quickbite.cart.client.MenuServiceClient;
import com.quickbite.cart.dto.response.ApiClientResponse;
import com.quickbite.cart.dto.response.MenuItemClientResponse;
import com.quickbite.cart.dto.request.AddItemRequest;
import com.quickbite.cart.dto.request.ApplyPromoRequest;
import com.quickbite.cart.dto.request.UpdateQuantityRequest;
import com.quickbite.cart.dto.response.CartResponse;
import com.quickbite.cart.entity.Cart;
import com.quickbite.cart.entity.CartItem;
import com.quickbite.cart.exception.CartException;
import com.quickbite.cart.exception.ResourceNotFoundException;
import com.quickbite.cart.mapper.CartMapper;
import com.quickbite.cart.repository.CartItemRepository;
import com.quickbite.cart.repository.CartRepository;
import com.quickbite.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuServiceClient menuServiceClient;
    private final CartMapper cartMapper;

    // ─── Promo code table (production: move to DB / payment-service) ──────────
    // Format: code -> discount percentage
    private static final java.util.Map<String, BigDecimal> PROMO_CODES = java.util.Map.of(
            "WELCOME10", BigDecimal.valueOf(10),
            "SAVE20",    BigDecimal.valueOf(20),
            "FLAT50",    BigDecimal.valueOf(50)
    );

    // ═══════════════════════════════════════════════════════════════════
    //  GET CART
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCartByCustomer(Long customerId) {
        Cart cart = getOrCreateCart(customerId, null);
        return cartMapper.toCartResponse(cart);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  ADD ITEM
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public CartResponse addItem(Long customerId, AddItemRequest request) {
        log.info("Customer {} adding item {} from restaurant {}",
                customerId, request.getMenuItemId(), request.getRestaurantId());

        // 1. Validate item exists and is available via menu-service
        MenuItemClientResponse menuItem = fetchAndValidateMenuItem(request.getMenuItemId());

        // 2. Ensure item belongs to the requested restaurant
        if (!menuItem.getRestaurantId().equals(request.getRestaurantId())) {
            throw new CartException("Item does not belong to the specified restaurant");
        }

        // 3. Get or create cart — may trigger restaurant switch
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
                .orElse(null);

        if (cart == null) {
            // New cart
            cart = Cart.builder()
                    .customerId(customerId)
                    .restaurantId(request.getRestaurantId())
                    .build();
            cart = cartRepository.save(cart);
        } else if (!cart.getRestaurantId().equals(request.getRestaurantId())) {
            // Different restaurant — clear existing cart
            log.info("Restaurant switch detected for customer {}. Clearing cart.", customerId);
            cart.clearItems();
            cart.setRestaurantId(request.getRestaurantId());
        }

        // 4. Check if item already in cart — if so, increment quantity
        Optional<CartItem> existingItem = cartItemRepository
                .findByCartCartIdAndMenuItemId(cart.getCartId(), request.getMenuItemId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            if (request.getCustomization() != null) {
                item.setCustomization(request.getCustomization());
            }
        } else {
            // 5. Build new CartItem with price snapshot
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .menuItemId(menuItem.getItemId())
                    .itemName(menuItem.getName())
                    .basePrice(menuItem.getPrice())
                    .discountedPrice(menuItem.getDiscountedPrice())
                    .quantity(request.getQuantity())
                    .customization(request.getCustomization())
                    .imageUrl(menuItem.getImageUrl())
                    .isVeg(menuItem.getIsVeg())
                    .build();
            cart.getItems().add(newItem);
        }

        // 6. Recalculate totals and persist
        cart.recalculateTotals();
        Cart saved = cartRepository.save(cart);
        log.info("Item added. Cart {} now has {} items, total={}",
                saved.getCartId(), saved.getItems().size(), saved.getTotalPrice());
        return cartMapper.toCartResponse(saved);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  REMOVE ITEM
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public CartResponse removeItem(Long customerId, Long cartItemId) {
        log.info("Customer {} removing cart item {}", customerId, cartItemId);
        Cart cart = findCartByCustomer(customerId);

        CartItem item = findCartItemById(cart, cartItemId);
        cart.getItems().remove(item);
        cart.recalculateTotals();

        // If cart is now empty, reset restaurant binding
        if (cart.getItems().isEmpty()) {
            cart.setPromoCode(null);
            cart.setDiscountAmount(BigDecimal.ZERO);
        }

        return cartMapper.toCartResponse(cartRepository.save(cart));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  UPDATE QUANTITY
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public CartResponse updateQuantity(Long customerId, Long cartItemId, UpdateQuantityRequest request) {
        log.info("Customer {} updating quantity of cart item {} to {}",
                customerId, cartItemId, request.getQuantity());
        Cart cart = findCartByCustomer(customerId);
        CartItem item = findCartItemById(cart, cartItemId);

        if (request.getQuantity() == 0) {
            // Remove item
            cart.getItems().remove(item);
        } else {
            item.setQuantity(request.getQuantity());
        }

        cart.recalculateTotals();
        return cartMapper.toCartResponse(cartRepository.save(cart));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  CLEAR CART
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public void clearCart(Long customerId) {
        log.info("Clearing cart for customer {}", customerId);
        cartRepository.findByCustomerId(customerId).ifPresent(cart -> {
            cart.clearItems();
            cartRepository.save(cart);
        });
    }

    // ═══════════════════════════════════════════════════════════════════
    //  PROMO CODE
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public CartResponse applyPromoCode(Long customerId, ApplyPromoRequest request) {
        String code = request.getPromoCode().toUpperCase().trim();
        log.info("Customer {} applying promo code '{}'", customerId, code);

        Cart cart = findCartByCustomer(customerId);

        if (cart.getItems().isEmpty()) {
            throw new CartException("Cannot apply promo code to an empty cart");
        }

        BigDecimal discountPercent = PROMO_CODES.get(code);
        if (discountPercent == null) {
            throw new CartException("Invalid or expired promo code: " + code);
        }

        // discount = subTotal * percent / 100
        BigDecimal discount = cart.getSubTotal()
                .multiply(discountPercent)
                .divide(BigDecimal.valueOf(100));

        cart.setPromoCode(code);
        cart.setDiscountAmount(discount);
        cart.recalculateTotals();

        log.info("Promo '{}' applied. Discount={}, New total={}", code, discount, cart.getTotalPrice());
        return cartMapper.toCartResponse(cartRepository.save(cart));
    }

    @Override
    public CartResponse removePromoCode(Long customerId) {
        Cart cart = findCartByCustomer(customerId);
        cart.setPromoCode(null);
        cart.setDiscountAmount(BigDecimal.ZERO);
        cart.recalculateTotals();
        return cartMapper.toCartResponse(cartRepository.save(cart));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  ADMIN — ALL CARTS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<CartResponse> getAllCarts() {
        return cartRepository.findAll()
                .stream()
                .map(cartMapper::toCartResponse)
                .collect(Collectors.toList());
    }

    // ═══════════════════════════════════════════════════════════════════
    //  INTERNAL — CHECKOUT (called by Order-Service)
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public Cart getAndClearCartForCheckout(Long customerId) {
        log.info("Checkout initiated for customer {} — snapshotting and clearing cart", customerId);
        Cart cart = cartRepository.findByCustomerIdWithItems(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active cart found for customer: " + customerId));

        if (cart.getItems().isEmpty()) {
            throw new CartException("Cannot checkout with an empty cart");
        }

        // Clear but return the pre-clear snapshot
        Cart snapshot = cart; // JPA still tracks the state
        cart.clearItems();
        cartRepository.save(cart);
        return snapshot;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Private helpers
    // ═══════════════════════════════════════════════════════════════════

    private Cart getOrCreateCart(Long customerId, Long restaurantId) {
        return cartRepository.findByCustomerIdWithItems(customerId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .customerId(customerId)
                            .restaurantId(restaurantId != null ? restaurantId : 0L)
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private Cart findCartByCustomer(Long customerId) {
        return cartRepository.findByCustomerIdWithItems(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No cart found for customer: " + customerId));
    }

    private CartItem findCartItemById(Cart cart, Long cartItemId) {
        return cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found with ID: " + cartItemId));
    }

    private MenuItemClientResponse fetchAndValidateMenuItem(Long menuItemId) {
        ApiClientResponse<MenuItemClientResponse> response =
                menuServiceClient.getMenuItemById(menuItemId);

        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new CartException("Menu item not found or menu-service unavailable (itemId=" + menuItemId + ")");
        }

        MenuItemClientResponse item = response.getData();

        if (Boolean.FALSE.equals(item.getIsActive())) {
            throw new CartException("Menu item is no longer active: " + item.getName());
        }
        if (Boolean.FALSE.equals(item.getIsAvailable())) {
            throw new CartException("Menu item is currently out of stock: " + item.getName());
        }
        return item;
    }
}