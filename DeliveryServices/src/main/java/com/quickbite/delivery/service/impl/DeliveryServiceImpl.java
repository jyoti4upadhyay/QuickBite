package com.quickbite.delivery.service.impl;

import com.quickbite.delivery.dto.request.RegisterAgentRequest;
import com.quickbite.delivery.dto.request.UpdateAvailabilityRequest;
import com.quickbite.delivery.dto.request.UpdateLocationRequest;
import com.quickbite.delivery.dto.request.UpdateRatingRequest;
import com.quickbite.delivery.dto.response.DeliveryAgentResponse;
import com.quickbite.delivery.dto.response.LocationUpdateResponse;
import com.quickbite.delivery.entity.DeliveryAgent;
import com.quickbite.delivery.exception.DeliveryException;
import com.quickbite.delivery.exception.ResourceNotFoundException;
import com.quickbite.delivery.mapper.DeliveryMapper;
import com.quickbite.delivery.repository.DeliveryRepository;
import com.quickbite.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryMapper deliveryMapper;

    /**
     * SimpMessagingTemplate is the Spring WebSocket STOMP broadcaster.
     * It pushes messages to all clients subscribed to a given topic.
     */
    private final SimpMessagingTemplate messagingTemplate;

    // ═══════════════════════════════════════════════════════════════════
    //  REGISTRATION
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public DeliveryAgentResponse registerAgent(RegisterAgentRequest request) {
        log.info("Registering delivery agent for userId={}", request.getUserId());

        if (deliveryRepository.existsByUserId(request.getUserId())) {
            throw new DeliveryException(
                    "Delivery agent already registered for userId: " + request.getUserId());
        }

        DeliveryAgent agent = deliveryMapper.toDeliveryAgent(request);
        DeliveryAgent saved = deliveryRepository.save(agent);

        log.info("Agent registered — agentId={}, awaiting admin verification", saved.getAgentId());
        return deliveryMapper.toDeliveryAgentResponse(saved);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  READ
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public DeliveryAgentResponse getAgentById(Long agentId) {
        return deliveryMapper.toDeliveryAgentResponse(findActiveAgentById(agentId));
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryAgentResponse getAgentByUserId(Long userId) {
        DeliveryAgent agent = deliveryRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found for userId: " + userId));
        return deliveryMapper.toDeliveryAgentResponse(agent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAllAgents() {
        return deliveryMapper.toDeliveryAgentResponseList(deliveryRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getPendingVerificationAgents() {
        return deliveryMapper.toDeliveryAgentResponseList(
                deliveryRepository.findByIsVerifiedFalseAndIsActiveTrue());
    }

    // ═══════════════════════════════════════════════════════════════════
    //  ADMIN OPERATIONS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public DeliveryAgentResponse verifyAgent(Long agentId) {
        log.info("Admin verifying agentId={}", agentId);
        DeliveryAgent agent = findActiveAgentById(agentId);

        if (agent.getIsVerified()) {
            throw new DeliveryException("Agent is already verified: agentId=" + agentId);
        }

        agent.setIsVerified(true);
        DeliveryAgent saved = deliveryRepository.save(agent);
        log.info("Agent {} verified and activated", agentId);
        return deliveryMapper.toDeliveryAgentResponse(saved);
    }

    @Override
    public DeliveryAgentResponse deactivateAgent(Long agentId) {
        log.info("Admin deactivating agentId={}", agentId);
        DeliveryAgent agent = findActiveAgentById(agentId);
        agent.setIsActive(false);
        agent.setIsAvailable(false);
        return deliveryMapper.toDeliveryAgentResponse(deliveryRepository.save(agent));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  AVAILABILITY TOGGLE
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public DeliveryAgentResponse updateAvailability(Long agentId, UpdateAvailabilityRequest request) {
        log.info("Updating availability for agentId={} → {}", agentId, request.getIsAvailable());
        DeliveryAgent agent = findActiveAgentById(agentId);

        if (!agent.getIsVerified()) {
            throw new DeliveryException(
                    "Agent must be verified before going online. Please await admin approval.");
        }

        agent.setIsAvailable(request.getIsAvailable());
        DeliveryAgent saved = deliveryRepository.save(agent);
        log.info("Agent {} is now {}", agentId, request.getIsAvailable() ? "ONLINE" : "OFFLINE");
        return deliveryMapper.toDeliveryAgentResponse(saved);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  LIVE GPS LOCATION — core real-time feature
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Called by the agent's app every ~15 seconds.
     *
     * Flow:
     *  1. Validate agent is active + verified
     *  2. Persist new GPS coords to the DB
     *  3. Broadcast LocationUpdateResponse over STOMP WebSocket
     *     to topic /topic/location/{orderId}
     *     → customer's browser receives it in real time
     */
    @Override
    public LocationUpdateResponse updateLocation(Long agentId, Long orderId,
                                                  UpdateLocationRequest request) {
        log.debug("GPS update — agentId={}, orderId={}, lat={}, lng={}",
                agentId, orderId, request.getLatitude(), request.getLongitude());

        DeliveryAgent agent = findActiveAgentById(agentId);

        if (!agent.getIsVerified()) {
            throw new DeliveryException("Unverified agent cannot push location updates");
        }

        // 1. Persist to DB
        agent.updateLocation(request.getLatitude(), request.getLongitude());
        deliveryRepository.save(agent);

        // 2. Build WebSocket payload
        LocationUpdateResponse payload = LocationUpdateResponse.builder()
                .agentId(agentId)
                .orderId(orderId)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .updatedAt(LocalDateTime.now())
                .build();

        // 3. Broadcast to STOMP topic — all subscribers (customer tracking page) receive this
        String topic = "/topic/location/" + orderId;
        messagingTemplate.convertAndSend(topic, payload);
        log.debug("GPS broadcast sent to WebSocket topic: {}", topic);

        return payload;
    }

    // ═══════════════════════════════════════════════════════════════════
    //  GEO-PROXIMITY LOOKUP
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getNearbyAgents(Double lat, Double lng,
                                                        Double radiusKm, int limit) {
        log.debug("Nearby agents search: lat={}, lng={}, radius={}km, limit={}",
                lat, lng, radiusKm, limit);
        List<DeliveryAgent> agents =
                deliveryRepository.findNearbyAvailableAgents(lat, lng, radiusKm, limit);
        log.debug("Found {} nearby agents", agents.size());
        return deliveryMapper.toDeliveryAgentResponseList(agents);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  ORDER LIFECYCLE HOOKS
    //  Called by OrderEventListener when orders change status
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public DeliveryAgentResponse assignOrder(Long agentId) {
        log.info("Marking agent {} as busy (order assigned)", agentId);
        DeliveryAgent agent = findActiveAgentById(agentId);

        if (!agent.getIsAvailable()) {
            throw new DeliveryException("Agent " + agentId + " is not available for assignment");
        }

        // Agent becomes unavailable while delivering
        agent.setIsAvailable(false);
        return deliveryMapper.toDeliveryAgentResponse(deliveryRepository.save(agent));
    }

    @Override
    public DeliveryAgentResponse completeDelivery(Long agentId) {
        log.info("Marking delivery complete for agentId={}", agentId);
        DeliveryAgent agent = findActiveAgentById(agentId);

        agent.incrementDeliveries();
        agent.setIsAvailable(true); // agent is free again
        return deliveryMapper.toDeliveryAgentResponse(deliveryRepository.save(agent));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  RATING
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public DeliveryAgentResponse updateRating(Long agentId, UpdateRatingRequest request) {
        log.info("Updating rating for agentId={} — new rating={}", agentId, request.getRating());
        DeliveryAgent agent = findActiveAgentById(agentId);

        // Weighted running average maintained inside the entity
        agent.updateRating(request.getRating());
        return deliveryMapper.toDeliveryAgentResponse(deliveryRepository.save(agent));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  ANALYTICS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public long countAvailableAgents() {
        return deliveryRepository.countByIsAvailableTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public long countVerifiedAgents() {
        return deliveryRepository.countByIsVerifiedTrue();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Private helpers
    // ═══════════════════════════════════════════════════════════════════

    private DeliveryAgent findActiveAgentById(Long agentId) {
        return deliveryRepository.findByAgentIdAndIsActiveTrue(agentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with ID: " + agentId));
    }
}
