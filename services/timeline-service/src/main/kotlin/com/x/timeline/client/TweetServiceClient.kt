package com.x.timeline.client

import com.x.timeline.dto.TweetPageResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class TweetServiceClient(
    private val tweetServiceWebClient: WebClient
) {
    suspend fun getTimelineTweets(userIds: List<Long>, page: Int, size: Int): TweetPageResponse {
        return try {
            tweetServiceWebClient.post()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/v1/tweets/timeline")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build()
                }
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(userIds)
                .retrieve()
                .awaitBody<TweetPageResponse>()
        } catch (e: Exception) {
            TweetPageResponse(
                content = emptyList(),
                page = page,
                size = size,
                totalElements = 0,
                totalPages = 0
            )
        }
    }
}
