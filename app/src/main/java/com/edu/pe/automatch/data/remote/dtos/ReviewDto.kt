package com.edu.pe.automatch.data.remote.dtos

data class ReviewRequestDto(
    val content: String,
    val mechanicId: Long,
    val driverId: Long,
    val serviceId: Long,
    val serviceFinished: Boolean
)

data class ReviewResponseDto(
    val id: Long,
    val content: String,
    val mechanicId: Long,
    val driverId: Long,
    val serviceId: Long,
    val serviceFinished: Boolean,
    val createdAt: String? = null,
    val edited: Boolean = false
)

data class RatingRequestDto(
    val score: Int,
    val mechanicId: Long,
    val driverId: Long,
    val serviceId: Long,
    val serviceFinished: Boolean
)

data class RatingResponseDto(
    val id: Long,
    val score: Int,
    val mechanicId: Long,
    val driverId: Long,
    val serviceId: Long,
    val serviceFinished: Boolean,
    val createdAt: String? = null,
    val edited: Boolean = false
)

// Body para PUT /api/v1/reputation/reviews/{id}
data class ReviewUpdateDto(
    val content: String,
    val serviceFinished: Boolean
)

// Body para PUT /api/v1/reputation/ratings/{id}
data class RatingUpdateDto(
    val score: Int,
    val serviceFinished: Boolean
)
data class ReputationSummaryDto(
    val averageRating: Double,
    val totalRatings: Int? = null,
    val totalReviews: Int
)
