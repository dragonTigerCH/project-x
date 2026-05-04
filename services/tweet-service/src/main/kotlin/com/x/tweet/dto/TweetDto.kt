package com.x.tweet.dto

import com.x.tweet.entity.Tweet
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class CreateTweetRequest(
    @field:NotBlank(message = "Content cannot be blank")
    @field:Size(max = 280, message = "Content must be at most 280 characters")
    val content: String,

    val mediaUrl: String? = null,
    val location: String? = null
)

data class TweetResponse(
    val id: Long,
    val userId: Long,
    val content: String,
    val mediaUrl: String?,
    val location: String?,
    val likeCount: Int,
    val retweetCount: Int,
    val createdAt: LocalDateTime
) {
    companion object {
        fun from(tweet: Tweet) = TweetResponse(
            id = tweet.id,
            userId = tweet.userId,
            content = tweet.content,
            mediaUrl = tweet.mediaUrl,
            location = tweet.location,
            likeCount = tweet.likeCount,
            retweetCount = tweet.retweetCount,
            createdAt = tweet.createdAt
        )
    }
}

data class TweetPageResponse(
    val content: List<TweetResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
