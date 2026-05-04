package com.x.timeline.dto

import java.time.LocalDateTime

// User Service Response
data class UserProfileDto(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val profilePictureUrl: String?
)

data class UserPageResponse(
    val content: List<UserProfileDto>
)

// Tweet Service Response
data class TweetResponse(
    val id: Long,
    val userId: Long,
    val content: String,
    val mediaUrl: String?,
    val location: String?,
    val likeCount: Int,
    val retweetCount: Int,
    val createdAt: LocalDateTime
)

data class TweetPageResponse(
    val content: List<TweetResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)

// Timeline Response
data class TimelineItemDto(
    val tweet: TweetResponse,
    val author: UserProfileDto
)

data class TimelineResponse(
    val items: List<TimelineItemDto>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
