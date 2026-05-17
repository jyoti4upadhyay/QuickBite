package com.quickbite.delivery.service;

import com.quickbite.delivery.dto.request.RegisterAgentRequest;
import com.quickbite.delivery.dto.request.UpdateAvailabilityRequest;
import com.quickbite.delivery.dto.request.UpdateLocationRequest;
import com.quickbite.delivery.dto.request.UpdateRatingRequest;
import com.quickbite.delivery.dto.response.DeliveryAgentResponse;
import com.quickbite.delivery.dto.response.LocationUpdateResponse;

import java.util.List;

public interface DeliveryService {

    // ── Registration & profile ─────────────────────────────────────────────
    DeliveryAgentResponse registerAgent(RegisterAgentRequest request);
    DeliveryAgentResponse getAgentById(Long agentId);
    DeliveryAgentResponse getAgentByUserId(Long userId);
    List<DeliveryAgentResponse> getAllAgents();
    List<DeliveryAgentResponse> getPendingVerificationAgents();

    // ── Admin operations ───────────────────────────────────────────────────
    DeliveryAgentResponse verifyAgent(Long agentId);
    DeliveryAgentResponse deactivateAgent(Long agentId);

    // ── Availability toggle ────────────────────────────────────────────────
    DeliveryAgentResponse updateAvailability(Long agentId, UpdateAvailabilityRequest request);

    // ── Live GPS location ──────────────────────────────────────────────────

    /**
     * Called every N seconds by the agent's mobile app.
     * Persists new GPS coordinates and broadcasts the update
     * over WebSocket to all subscribers of /topic/location/{orderId}.
     *
     * @param agentId  the delivery agent
     * @param orderId  active order — used as WebSocket topic key
     * @param request  new lat/lng
     */
    LocationUpdateResponse updateLocation(Long agentId, Long orderId,
                                          UpdateLocationRequest request);

    // ── Geo-proximity lookup ───────────────────────────────────────────────
    List<DeliveryAgentResponse> getNearbyAgents(Double lat, Double lng,
                                                 Double radiusKm, int limit);

    // ── Order lifecycle hooks ──────────────────────────────────────────────
    DeliveryAgentResponse assignOrder(Long agentId);   // marks agent busy
    DeliveryAgentResponse completeDelivery(Long agentId); // marks agent free + increments count

    // ── Rating ────────────────────────────────────────────────────────────
    DeliveryAgentResponse updateRating(Long agentId, UpdateRatingRequest request);

    // ── Analytics ─────────────────────────────────────────────────────────
    long countAvailableAgents();
    long countVerifiedAgents();
}
