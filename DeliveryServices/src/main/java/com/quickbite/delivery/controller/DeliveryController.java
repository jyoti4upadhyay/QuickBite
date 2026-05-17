package com.quickbite.delivery.controller;

import com.quickbite.delivery.dto.request.*;
import com.quickbite.delivery.dto.response.ApiResponse;
import com.quickbite.delivery.dto.response.DeliveryAgentResponse;
import com.quickbite.delivery.dto.response.LocationUpdateResponse;
import com.quickbite.delivery.service.DeliveryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
@Slf4j
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/agents/register")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> registerAgent(
            @Valid @RequestBody RegisterAgentRequest request,
            HttpServletRequest servletRequest) {

        String role = getRole(servletRequest);
        Long tokenUserId = getUserIdSafely(servletRequest);

        if (!"ADMIN".equals(role) && tokenUserId != null) {
            request.setUserId(tokenUserId);
        }

        DeliveryAgentResponse response = deliveryService.registerAgent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(
                        "Agent registered successfully. Awaiting admin verification.",
                        response
                ));
    }

    @GetMapping("/agents/{agentId}")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT', 'RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> getAgentById(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                ApiResponse.success(deliveryService.getAgentById(agentId))
        );
    }

    @GetMapping("/agents/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> getAgentByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ApiResponse.success(deliveryService.getAgentByUserId(userId))
        );
    }

    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DeliveryAgentResponse>>> getAllAgents() {

        return ResponseEntity.ok(
                ApiResponse.success(deliveryService.getAllAgents())
        );
    }

    @GetMapping("/agents/pending-verification")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DeliveryAgentResponse>>> getPendingAgents() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Pending verification agents",
                        deliveryService.getPendingVerificationAgents()
                )
        );
    }

    @PatchMapping("/agents/{agentId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> verifyAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Agent verified successfully",
                        deliveryService.verifyAgent(agentId)
                )
        );
    }

    @PatchMapping("/agents/{agentId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> deactivateAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Agent deactivated",
                        deliveryService.deactivateAgent(agentId)
                )
        );
    }

    @PatchMapping("/agents/{agentId}/availability")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> updateAvailability(
            @PathVariable Long agentId,
            @Valid @RequestBody UpdateAvailabilityRequest request) {

        DeliveryAgentResponse response =
                deliveryService.updateAvailability(agentId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        Boolean.TRUE.equals(request.getIsAvailable())
                                ? "Agent is now online"
                                : "Agent is now offline",
                        response
                )
        );
    }

    @PostMapping("/agents/{agentId}/location/{orderId}")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<LocationUpdateResponse>> updateLocation(
            @PathVariable Long agentId,
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateLocationRequest request) {

        LocationUpdateResponse response =
                deliveryService.updateLocation(agentId, orderId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Location updated and broadcast",
                        response
                )
        );
    }

    @GetMapping("/agents/nearby")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
    public ResponseEntity<ApiResponse<List<DeliveryAgentResponse>>> getNearbyAgents(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radiusKm,
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Nearby agents found",
                        deliveryService.getNearbyAgents(lat, lng, radiusKm, limit)
                )
        );
    }

    @PatchMapping("/agents/{agentId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> assignOrder(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Agent assigned to order",
                        deliveryService.assignOrder(agentId)
                )
        );
    }

    @PatchMapping("/agents/{agentId}/complete")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> completeDelivery(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Delivery completed",
                        deliveryService.completeDelivery(agentId)
                )
        );
    }

    @PatchMapping("/agents/{agentId}/rating")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<DeliveryAgentResponse>> updateRating(
            @PathVariable Long agentId,
            @Valid @RequestBody UpdateRatingRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Rating updated",
                        deliveryService.updateRating(agentId, request)
                )
        );
    }

    @GetMapping("/analytics/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getAgentCounts() {

        Map<String, Long> counts = Map.of(
                "availableAgents", deliveryService.countAvailableAgents(),
                "verifiedAgents", deliveryService.countVerifiedAgents()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Agent counts", counts)
        );
    }

    private Long getUserIdSafely(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");

        if (userId == null) {
            log.warn("userId missing from JWT request attribute");
            return null;
        }

        try {
            if (userId instanceof Long id) {
                return id;
            }

            if (userId instanceof Integer id) {
                return id.longValue();
            }

            return Long.valueOf(userId.toString());
        } catch (Exception e) {
            log.warn("Invalid userId in JWT request attribute: {}", userId);
            return null;
        }
    }

    private String getRole(HttpServletRequest request) {
        Object role = request.getAttribute("role");

        if (role == null) {
            log.warn("role missing from JWT request attribute");
            return "DELIVERY_AGENT";
        }

        return role.toString().replace("ROLE_", "");
    }
}