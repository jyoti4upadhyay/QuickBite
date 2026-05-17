package com.quickbite.delivery.service;

import com.quickbite.delivery.dto.request.RegisterAgentRequest;
import com.quickbite.delivery.dto.request.UpdateAvailabilityRequest;
import com.quickbite.delivery.dto.request.UpdateLocationRequest;
import com.quickbite.delivery.dto.request.UpdateRatingRequest;
import com.quickbite.delivery.dto.response.DeliveryAgentResponse;
import com.quickbite.delivery.dto.response.LocationUpdateResponse;
import com.quickbite.delivery.entity.DeliveryAgent;
import com.quickbite.delivery.entity.VehicleType;
import com.quickbite.delivery.exception.DeliveryException;
import com.quickbite.delivery.exception.ResourceNotFoundException;
import com.quickbite.delivery.mapper.DeliveryMapper;
import com.quickbite.delivery.repository.DeliveryRepository;
import com.quickbite.delivery.service.impl.DeliveryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private DeliveryMapper deliveryMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    @Test
    void registerAgent_ShouldRegisterAgent_WhenUserIdDoesNotExist() {
        RegisterAgentRequest request = RegisterAgentRequest.builder()
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .documentUrl("doc.png")
                .build();

        DeliveryAgent agent = DeliveryAgent.builder()
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .documentUrl("doc.png")
                .isAvailable(false)
                .isVerified(false)
                .isActive(true)
                .avgRating(BigDecimal.ZERO)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();

        DeliveryAgent savedAgent = DeliveryAgent.builder()
                .agentId(10L)
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .documentUrl("doc.png")
                .isAvailable(false)
                .isVerified(false)
                .isActive(true)
                .avgRating(BigDecimal.ZERO)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();

        DeliveryAgentResponse response = DeliveryAgentResponse.builder()
                .agentId(10L)
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .isAvailable(false)
                .isVerified(false)
                .isActive(true)
                .avgRating(0.0)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();

        when(deliveryRepository.existsByUserId(1L)).thenReturn(false);
        when(deliveryMapper.toDeliveryAgent(request)).thenReturn(agent);
        when(deliveryRepository.save(agent)).thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent)).thenReturn(response);

        DeliveryAgentResponse result = deliveryService.registerAgent(request);

        assertNotNull(result);
        assertEquals(10L, result.getAgentId());
        assertEquals("Rahul Sharma", result.getFullName());
        assertFalse(result.getIsVerified());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void registerAgent_ShouldThrowException_WhenUserAlreadyRegistered() {
        RegisterAgentRequest request = RegisterAgentRequest.builder()
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .build();

        when(deliveryRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DeliveryException.class, () -> deliveryService.registerAgent(request));

        verify(deliveryRepository, never()).save(any(DeliveryAgent.class));
    }

    @Test
    void getAgentById_ShouldReturnAgent_WhenAgentExists() {
        Long agentId = 10L;

        DeliveryAgent agent = createVerifiedAvailableAgent();

        DeliveryAgentResponse response = createResponse();

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryMapper.toDeliveryAgentResponse(agent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.getAgentById(agentId);

        assertNotNull(result);
        assertEquals(agentId, result.getAgentId());
        assertEquals("Rahul Sharma", result.getFullName());
    }

    @Test
    void getAgentById_ShouldThrowException_WhenAgentNotFound() {
        Long agentId = 10L;

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> deliveryService.getAgentById(agentId));
    }

    @Test
    void verifyAgent_ShouldVerifyAgent_WhenAgentIsNotVerified() {
        Long agentId = 10L;

        DeliveryAgent agent = createUnverifiedAgent();

        DeliveryAgent savedAgent = createUnverifiedAgent();
        savedAgent.setIsVerified(true);

        DeliveryAgentResponse response = createResponse();
        response.setIsVerified(true);

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.verifyAgent(agentId);

        assertNotNull(result);
        assertTrue(result.getIsVerified());
        assertTrue(agent.getIsVerified());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void verifyAgent_ShouldThrowException_WhenAlreadyVerified() {
        Long agentId = 10L;

        DeliveryAgent agent = createVerifiedAvailableAgent();

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));

        assertThrows(DeliveryException.class, () -> deliveryService.verifyAgent(agentId));

        verify(deliveryRepository, never()).save(any(DeliveryAgent.class));
    }

    @Test
    void updateAvailability_ShouldUpdateAvailability_WhenAgentVerified() {
        Long agentId = 10L;

        UpdateAvailabilityRequest request = UpdateAvailabilityRequest.builder()
                .isAvailable(true)
                .build();

        DeliveryAgent agent = createVerifiedUnavailableAgent();

        DeliveryAgent savedAgent = createVerifiedAvailableAgent();

        DeliveryAgentResponse response = createResponse();
        response.setIsAvailable(true);

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.updateAvailability(agentId, request);

        assertNotNull(result);
        assertTrue(result.getIsAvailable());
        assertTrue(agent.getIsAvailable());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void updateAvailability_ShouldThrowException_WhenAgentNotVerified() {
        Long agentId = 10L;

        UpdateAvailabilityRequest request = UpdateAvailabilityRequest.builder()
                .isAvailable(true)
                .build();

        DeliveryAgent agent = createUnverifiedAgent();

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));

        assertThrows(DeliveryException.class,
                () -> deliveryService.updateAvailability(agentId, request));

        verify(deliveryRepository, never()).save(any(DeliveryAgent.class));
    }

    @Test
    void updateLocation_ShouldUpdateAndBroadcastLocation_WhenAgentVerified() {
        Long agentId = 10L;
        Long orderId = 100L;

        UpdateLocationRequest request = UpdateLocationRequest.builder()
                .latitude(27.4924)
                .longitude(77.6737)
                .build();

        DeliveryAgent agent = createVerifiedAvailableAgent();

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(agent);

        LocationUpdateResponse result = deliveryService.updateLocation(agentId, orderId, request);

        assertNotNull(result);
        assertEquals(agentId, result.getAgentId());
        assertEquals(orderId, result.getOrderId());
        assertEquals(27.4924, result.getLatitude());
        assertEquals(77.6737, result.getLongitude());

        assertEquals(27.4924, agent.getCurrentLatitude());
        assertEquals(77.6737, agent.getCurrentLongitude());

        verify(deliveryRepository, times(1)).save(agent);
        verify(messagingTemplate, times(1))
                .convertAndSend(eq("/topic/location/" + orderId), any(LocationUpdateResponse.class));
    }

    @Test
    void assignOrder_ShouldMakeAgentUnavailable_WhenAgentAvailable() {
        Long agentId = 10L;

        DeliveryAgent agent = createVerifiedAvailableAgent();

        DeliveryAgent savedAgent = createVerifiedAvailableAgent();
        savedAgent.setIsAvailable(false);

        DeliveryAgentResponse response = createResponse();
        response.setIsAvailable(false);

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.assignOrder(agentId);

        assertNotNull(result);
        assertFalse(result.getIsAvailable());
        assertFalse(agent.getIsAvailable());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void assignOrder_ShouldThrowException_WhenAgentNotAvailable() {
        Long agentId = 10L;

        DeliveryAgent agent = createVerifiedUnavailableAgent();

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));

        assertThrows(DeliveryException.class, () -> deliveryService.assignOrder(agentId));

        verify(deliveryRepository, never()).save(any(DeliveryAgent.class));
    }

    @Test
    void completeDelivery_ShouldIncrementDeliveriesAndMakeAgentAvailable() {
        Long agentId = 10L;

        DeliveryAgent agent = createVerifiedUnavailableAgent();
        agent.setTotalDeliveries(2);

        DeliveryAgent savedAgent = createVerifiedAvailableAgent();
        savedAgent.setTotalDeliveries(3);

        DeliveryAgentResponse response = createResponse();
        response.setTotalDeliveries(3);
        response.setIsAvailable(true);

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.completeDelivery(agentId);

        assertNotNull(result);
        assertEquals(3, result.getTotalDeliveries());
        assertTrue(result.getIsAvailable());
        assertEquals(3, agent.getTotalDeliveries());
        assertTrue(agent.getIsAvailable());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void updateRating_ShouldUpdateAverageRating() {
        Long agentId = 10L;

        UpdateRatingRequest request = UpdateRatingRequest.builder()
                .rating(5.0)
                .build();

        DeliveryAgent agent = createVerifiedAvailableAgent();
        agent.setAvgRating(BigDecimal.valueOf(4.00));
        agent.setTotalRatings(1);

        DeliveryAgent savedAgent = createVerifiedAvailableAgent();
        savedAgent.setAvgRating(BigDecimal.valueOf(4.50));
        savedAgent.setTotalRatings(2);

        DeliveryAgentResponse response = createResponse();
        response.setAvgRating(4.5);
        response.setTotalRatings(2);

        when(deliveryRepository.findByAgentIdAndIsActiveTrue(agentId))
                .thenReturn(Optional.of(agent));
        when(deliveryRepository.save(agent))
                .thenReturn(savedAgent);
        when(deliveryMapper.toDeliveryAgentResponse(savedAgent))
                .thenReturn(response);

        DeliveryAgentResponse result = deliveryService.updateRating(agentId, request);

        assertNotNull(result);
        assertEquals(4.5, result.getAvgRating());
        assertEquals(2, agent.getTotalRatings());

        verify(deliveryRepository, times(1)).save(agent);
    }

    @Test
    void getNearbyAgents_ShouldReturnNearbyAgents() {
        DeliveryAgent agent = createVerifiedAvailableAgent();
        DeliveryAgentResponse response = createResponse();

        when(deliveryRepository.findNearbyAvailableAgents(27.4924, 77.6737, 5.0, 10))
                .thenReturn(List.of(agent));

        when(deliveryMapper.toDeliveryAgentResponseList(List.of(agent)))
                .thenReturn(List.of(response));

        List<DeliveryAgentResponse> result =
                deliveryService.getNearbyAgents(27.4924, 77.6737, 5.0, 10);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getAgentId());
    }

    @Test
    void countAvailableAgents_ShouldReturnCount() {
        when(deliveryRepository.countByIsAvailableTrue()).thenReturn(5L);

        long result = deliveryService.countAvailableAgents();

        assertEquals(5L, result);
    }

    @Test
    void countVerifiedAgents_ShouldReturnCount() {
        when(deliveryRepository.countByIsVerifiedTrue()).thenReturn(8L);

        long result = deliveryService.countVerifiedAgents();

        assertEquals(8L, result);
    }

    private DeliveryAgent createVerifiedAvailableAgent() {
        return DeliveryAgent.builder()
                .agentId(10L)
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .documentUrl("doc.png")
                .isAvailable(true)
                .isVerified(true)
                .isActive(true)
                .avgRating(BigDecimal.ZERO)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();
    }

    private DeliveryAgent createVerifiedUnavailableAgent() {
        DeliveryAgent agent = createVerifiedAvailableAgent();
        agent.setIsAvailable(false);
        return agent;
    }

    private DeliveryAgent createUnverifiedAgent() {
        return DeliveryAgent.builder()
                .agentId(10L)
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .documentUrl("doc.png")
                .isAvailable(false)
                .isVerified(false)
                .isActive(true)
                .avgRating(BigDecimal.ZERO)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();
    }

    private DeliveryAgentResponse createResponse() {
        return DeliveryAgentResponse.builder()
                .agentId(10L)
                .userId(1L)
                .fullName("Rahul Sharma")
                .phone("9876543210")
                .vehicleType(VehicleType.BIKE)
                .vehicleNumber("UP85AB1234")
                .isAvailable(true)
                .isVerified(true)
                .isActive(true)
                .avgRating(0.0)
                .totalDeliveries(0)
                .totalRatings(0)
                .build();
    }
}