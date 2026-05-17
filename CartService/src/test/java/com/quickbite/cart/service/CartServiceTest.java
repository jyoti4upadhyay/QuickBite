package com.quickbite.cart.service;

import com.quickbite.cart.client.MenuServiceClient;
import com.quickbite.cart.dto.request.AddItemRequest;
import com.quickbite.cart.dto.request.ApplyPromoRequest;
import com.quickbite.cart.dto.request.UpdateQuantityRequest;
import com.quickbite.cart.dto.response.ApiClientResponse;
import com.quickbite.cart.dto.response.CartResponse;
import com.quickbite.cart.dto.response.MenuItemClientResponse;
import com.quickbite.cart.entity.Cart;
import com.quickbite.cart.entity.CartItem;
import com.quickbite.cart.exception.CartException;
import com.quickbite.cart.exception.ResourceNotFoundException;
import com.quickbite.cart.mapper.CartMapper;
import com.quickbite.cart.repository.CartItemRepository;
import com.quickbite.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private MenuServiceClient menuServiceClient;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    @Test
    void getCartByCustomer_ShouldReturnCartResponse_WhenCartExists() {
        Long customerId = 1L;

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartResponse response = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .itemCount(0)
                .subTotal(BigDecimal.ZERO)
                .totalPrice(BigDecimal.ZERO)
                .build();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        when(cartMapper.toCartResponse(cart))
                .thenReturn(response);

        CartResponse result = cartService.getCartByCustomer(customerId);

        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(101L, result.getRestaurantId());

        verify(cartRepository, times(1)).findByCustomerIdWithItems(customerId);
        verify(cartMapper, times(1)).toCartResponse(cart);
    }

    @Test
    void addItem_ShouldAddNewItem_WhenCartDoesNotExist() {
        Long customerId = 1L;

        AddItemRequest request = AddItemRequest.builder()
                .menuItemId(501L)
                .restaurantId(101L)
                .quantity(2)
                .customization("extra cheese")
                .build();

        MenuItemClientResponse menuItem = MenuItemClientResponse.builder()
                .itemId(501L)
                .restaurantId(101L)
                .name("Burger")
                .price(BigDecimal.valueOf(100))
                .discountedPrice(BigDecimal.valueOf(80))
                .imageUrl("burger.png")
                .isVeg(true)
                .isActive(true)
                .isAvailable(true)
                .build();

        ApiClientResponse<MenuItemClientResponse> apiResponse =
                new ApiClientResponse<>(true, "success", menuItem, 200);

        Cart savedEmptyCart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartResponse cartResponse = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .itemCount(1)
                .subTotal(BigDecimal.valueOf(160))
                .totalPrice(BigDecimal.valueOf(160))
                .build();

        when(menuServiceClient.getMenuItemById(501L)).thenReturn(apiResponse);
        when(cartRepository.findByCustomerIdWithItems(customerId)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(savedEmptyCart);
        when(cartItemRepository.findByCartCartIdAndMenuItemId(10L, 501L)).thenReturn(Optional.empty());
        when(cartMapper.toCartResponse(any(Cart.class))).thenReturn(cartResponse);

        CartResponse result = cartService.addItem(customerId, request);

        assertNotNull(result);
        assertEquals(1, result.getItemCount());
        assertEquals(BigDecimal.valueOf(160), result.getTotalPrice());

        verify(menuServiceClient, times(1)).getMenuItemById(501L);
        verify(cartRepository, atLeastOnce()).save(any(Cart.class));
        verify(cartMapper, times(1)).toCartResponse(any(Cart.class));
    }

    @Test
    void addItem_ShouldThrowCartException_WhenMenuItemBelongsToDifferentRestaurant() {
        Long customerId = 1L;

        AddItemRequest request = AddItemRequest.builder()
                .menuItemId(501L)
                .restaurantId(101L)
                .quantity(2)
                .build();

        MenuItemClientResponse menuItem = MenuItemClientResponse.builder()
                .itemId(501L)
                .restaurantId(999L)
                .name("Burger")
                .price(BigDecimal.valueOf(100))
                .isVeg(true)
                .isActive(true)
                .isAvailable(true)
                .build();

        ApiClientResponse<MenuItemClientResponse> apiResponse =
                new ApiClientResponse<>(true, "success", menuItem, 200);

        when(menuServiceClient.getMenuItemById(501L)).thenReturn(apiResponse);

        assertThrows(CartException.class, () -> cartService.addItem(customerId, request));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void removeItem_ShouldRemoveItem_WhenItemExists() {
        Long customerId = 1L;
        Long cartItemId = 100L;

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(cartItemId)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(1)
                .isVeg(true)
                .build();

        cart.getItems().add(item);
        cart.recalculateTotals();

        CartResponse response = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .itemCount(0)
                .subTotal(BigDecimal.ZERO)
                .totalPrice(BigDecimal.ZERO)
                .build();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(cart))
                .thenReturn(cart);

        when(cartMapper.toCartResponse(cart))
                .thenReturn(response);

        CartResponse result = cartService.removeItem(customerId, cartItemId);

        assertNotNull(result);
        assertEquals(0, result.getItemCount());

        verify(cartRepository, times(1)).save(cart);
        verify(cartMapper, times(1)).toCartResponse(cart);
    }

    @Test
    void updateQuantity_ShouldUpdateQuantity_WhenItemExists() {
        Long customerId = 1L;
        Long cartItemId = 100L;

        UpdateQuantityRequest request = UpdateQuantityRequest.builder()
                .quantity(3)
                .build();

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(cartItemId)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(1)
                .isVeg(true)
                .build();

        cart.getItems().add(item);

        CartResponse response = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .itemCount(1)
                .subTotal(BigDecimal.valueOf(300))
                .totalPrice(BigDecimal.valueOf(300))
                .build();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(cart))
                .thenReturn(cart);

        when(cartMapper.toCartResponse(cart))
                .thenReturn(response);

        CartResponse result = cartService.updateQuantity(customerId, cartItemId, request);

        assertNotNull(result);
        assertEquals(3, item.getQuantity());
        assertEquals(BigDecimal.valueOf(300), cart.getTotalPrice());

        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void clearCart_ShouldClearCart_WhenCartExists() {
        Long customerId = 1L;

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(100L)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(1)
                .isVeg(true)
                .build();

        cart.getItems().add(item);

        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(cart))
                .thenReturn(cart);

        cartService.clearCart(customerId);

        assertTrue(cart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, cart.getTotalPrice());

        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void applyPromoCode_ShouldApplyPromo_WhenCodeIsValid() {
        Long customerId = 1L;

        ApplyPromoRequest request = ApplyPromoRequest.builder()
                .promoCode("WELCOME10")
                .build();

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(100L)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(2)
                .isVeg(true)
                .build();

        cart.getItems().add(item);
        cart.recalculateTotals();

        CartResponse response = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .itemCount(1)
                .promoCode("WELCOME10")
                .discountAmount(BigDecimal.valueOf(20))
                .subTotal(BigDecimal.valueOf(200))
                .totalPrice(BigDecimal.valueOf(180))
                .build();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(cart))
                .thenReturn(cart);

        when(cartMapper.toCartResponse(cart))
                .thenReturn(response);

        CartResponse result = cartService.applyPromoCode(customerId, request);

        assertNotNull(result);
        assertEquals("WELCOME10", cart.getPromoCode());
        assertEquals(BigDecimal.valueOf(20), cart.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(180), cart.getTotalPrice());

        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void applyPromoCode_ShouldThrowCartException_WhenCodeIsInvalid() {
        Long customerId = 1L;

        ApplyPromoRequest request = ApplyPromoRequest.builder()
                .promoCode("WRONGCODE")
                .build();

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(100L)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(1)
                .isVeg(true)
                .build();

        cart.getItems().add(item);
        cart.recalculateTotals();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        assertThrows(CartException.class, () -> cartService.applyPromoCode(customerId, request));

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void removePromoCode_ShouldRemovePromoCode_WhenCartExists() {
        Long customerId = 1L;

        Cart cart = Cart.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .promoCode("WELCOME10")
                .discountAmount(BigDecimal.valueOf(20))
                .subTotal(BigDecimal.valueOf(200))
                .totalPrice(BigDecimal.valueOf(180))
                .items(new ArrayList<>())
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(100L)
                .cart(cart)
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .quantity(2)
                .isVeg(true)
                .build();

        cart.getItems().add(item);

        CartResponse response = CartResponse.builder()
                .cartId(10L)
                .customerId(customerId)
                .restaurantId(101L)
                .promoCode(null)
                .discountAmount(BigDecimal.ZERO)
                .subTotal(BigDecimal.valueOf(200))
                .totalPrice(BigDecimal.valueOf(200))
                .build();

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(cart))
                .thenReturn(cart);

        when(cartMapper.toCartResponse(cart))
                .thenReturn(response);

        CartResponse result = cartService.removePromoCode(customerId);

        assertNotNull(result);
        assertNull(cart.getPromoCode());
        assertEquals(BigDecimal.ZERO, cart.getDiscountAmount());

        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void getAllCarts_ShouldReturnCartResponseList() {
        Cart cart1 = Cart.builder()
                .cartId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .items(new ArrayList<>())
                .build();

        Cart cart2 = Cart.builder()
                .cartId(2L)
                .customerId(2L)
                .restaurantId(102L)
                .items(new ArrayList<>())
                .build();

        CartResponse response1 = CartResponse.builder()
                .cartId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .build();

        CartResponse response2 = CartResponse.builder()
                .cartId(2L)
                .customerId(2L)
                .restaurantId(102L)
                .build();

        when(cartRepository.findAll()).thenReturn(List.of(cart1, cart2));
        when(cartMapper.toCartResponse(cart1)).thenReturn(response1);
        when(cartMapper.toCartResponse(cart2)).thenReturn(response2);

        List<CartResponse> result = cartService.getAllCarts();

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(cartRepository, times(1)).findAll();
    }

    @Test
    void getAndClearCartForCheckout_ShouldThrowException_WhenCartNotFound() {
        Long customerId = 1L;

        when(cartRepository.findByCustomerIdWithItems(customerId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.getAndClearCartForCheckout(customerId));

        verify(cartRepository, never()).save(any(Cart.class));
    }
}