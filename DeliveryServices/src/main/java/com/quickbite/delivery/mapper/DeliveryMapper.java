package com.quickbite.delivery.mapper;

import com.quickbite.delivery.dto.request.RegisterAgentRequest;
import com.quickbite.delivery.dto.response.DeliveryAgentResponse;
import com.quickbite.delivery.entity.DeliveryAgent;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DeliveryMapper {

    @Mapping(target = "agentId",          ignore = true)
    @Mapping(target = "isAvailable",      constant = "false")
    @Mapping(target = "isVerified",       constant = "false")
    @Mapping(target = "isActive",         constant = "true")
    @Mapping(target = "avgRating",        constant = "0.0")
    @Mapping(target = "totalDeliveries",  constant = "0")
    @Mapping(target = "totalRatings",     constant = "0")
    @Mapping(target = "currentLatitude",  ignore = true)
    @Mapping(target = "currentLongitude", ignore = true)
    @Mapping(target = "lastLocationUpdateAt", ignore = true)
    @Mapping(target = "createdAt",        ignore = true)
    @Mapping(target = "updatedAt",        ignore = true)
    DeliveryAgent toDeliveryAgent(RegisterAgentRequest request);

    DeliveryAgentResponse toDeliveryAgentResponse(DeliveryAgent agent);

    List<DeliveryAgentResponse> toDeliveryAgentResponseList(List<DeliveryAgent> agents);
}
