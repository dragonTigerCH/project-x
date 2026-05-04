package com.x.tweet.controller

import com.x.tweet.dto.CreateTweetRequest
import com.x.tweet.dto.TweetPageResponse
import com.x.tweet.dto.TweetResponse
import com.x.tweet.service.TweetService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/tweets")
class TweetController(
    private val tweetService: TweetService
) {
    @PostMapping
    fun createTweet(
        @RequestHeader("X-User-Id") userId: Long,  // JWT에서 추출할 예정
        @Valid @RequestBody request: CreateTweetRequest
    ): ResponseEntity<TweetResponse> {
        val tweet = tweetService.createTweet(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(tweet)
    }

    @GetMapping("/{id}")
    fun getTweetById(@PathVariable id: Long): ResponseEntity<TweetResponse> {
        val tweet = tweetService.getTweetById(id)
        return ResponseEntity.ok(tweet)
    }

    @GetMapping("/user/{userId}")
    fun getUserTweets(
        @PathVariable userId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<TweetPageResponse> {
        val tweets = tweetService.getUserTweets(userId, page, size)
        return ResponseEntity.ok(tweets)
    }

    @PostMapping("/timeline")
    fun getTimelineTweets(
        @RequestBody userIds: List<Long>,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<TweetPageResponse> {
        val tweets = tweetService.getTimelineTweets(userIds, page, size)
        return ResponseEntity.ok(tweets)
    }

    @DeleteMapping("/{id}")
    fun deleteTweet(
        @PathVariable id: Long,
        @RequestHeader("X-User-Id") userId: Long
    ): ResponseEntity<Void> {
        tweetService.deleteTweet(id, userId)
        return ResponseEntity.noContent().build()
    }
}
