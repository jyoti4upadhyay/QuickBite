package com.quickbite.review.mapper;

import com.quickbite.review.dto.request.CreateReviewRequest;
import com.quickbite.review.dto.response.ReviewResponse;
import com.quickbite.review.entity.Review;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReviewMapper {

    @Mapping(target = "reviewId",       ignore = true)
    @Mapping(target = "isVerified",     constant = "true")
    @Mapping(target = "isFlagged",      constant = "false")
    @Mapping(target = "isActive",       constant = "true")
    @Mapping(target = "flagReason",     ignore = true)
    @Mapping(target = "moderationNote", ignore = true)
    @Mapping(target = "createdAt",      ignore = true)
    @Mapping(target = "updatedAt",      ignore = true)
    Review toReview(CreateReviewRequest request);

    ReviewResponse toReviewResponse(Review review);

    List<ReviewResponse> toReviewResponseList(List<Review> reviews);
}