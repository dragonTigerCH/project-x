package com.x.timeline.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientConfig {
    @Value("\${services.user-service.url:http://localhost:8080}")
    private lateinit var userServiceUrl: String

    @Value("\${services.tweet-service.url:http://localhost:8081}")
    private lateinit var tweetServiceUrl: String

    @Bean
    fun userServiceWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(userServiceUrl)
            .build()
    }

    @Bean
    fun tweetServiceWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(tweetServiceUrl)
            .build()
    }
}
