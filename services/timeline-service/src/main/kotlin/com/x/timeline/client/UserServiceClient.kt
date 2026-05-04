package com.x.timeline.client

import com.x.timeline.dto.UserPageResponse
import com.x.timeline.dto.UserProfileDto
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class UserServiceClient(
    private val userServiceWebClient: WebClient
) {
    suspend fun getFollowingUsers(userId: Long): List<UserProfileDto> {
        return try {
            val response = userServiceWebClient.get()
                .uri("/api/v1/users/$userId/following")
                .retrieve()
                .awaitBody<UserPageResponse>()
            response.content
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserById(userId: Long): UserProfileDto? {
        return try {
            userServiceWebClient.get()
                .uri("/api/v1/users/$userId")
                .retrieve()
                .awaitBody<UserProfileDto>()
        } catch (e: Exception) {
            null
        }
    }
}
