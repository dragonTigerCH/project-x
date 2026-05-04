package com.x.tweet.service

import com.x.tweet.dto.CreateTweetRequest
import com.x.tweet.dto.TweetPageResponse
import com.x.tweet.dto.TweetResponse
import com.x.tweet.entity.Tweet
import com.x.tweet.exception.TweetNotFoundException
import com.x.tweet.exception.UnauthorizedAccessException
import com.x.tweet.repository.TweetRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TweetService(
    private val tweetRepository: TweetRepository
) {
    @Transactional
    fun createTweet(userId: Long, request: CreateTweetRequest): TweetResponse {
        val tweet = Tweet(
            userId = userId,
            content = request.content,
            mediaUrl = request.mediaUrl,
            location = request.location
        )
        val savedTweet = tweetRepository.save(tweet)
        return TweetResponse.from(savedTweet)
    }

    fun getTweetById(id: Long): TweetResponse {
        val tweet = tweetRepository.findById(id)
            .orElseThrow { TweetNotFoundException(id) }
        return TweetResponse.from(tweet)
    }

    fun getUserTweets(userId: Long, page: Int = 0, size: Int = 20): TweetPageResponse {
        val pageable = PageRequest.of(page, size)
        val tweetsPage = tweetRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)

        return TweetPageResponse(
            content = tweetsPage.content.map { TweetResponse.from(it) },
            page = tweetsPage.number,
            size = tweetsPage.size,
            totalElements = tweetsPage.totalElements,
            totalPages = tweetsPage.totalPages
        )
    }

    fun getTimelineTweets(userIds: List<Long>, page: Int = 0, size: Int = 20): TweetPageResponse {
        if (userIds.isEmpty()) {
            return TweetPageResponse(
                content = emptyList(),
                page = 0,
                size = size,
                totalElements = 0,
                totalPages = 0
            )
        }

        val pageable = PageRequest.of(page, size)
        val tweetsPage = tweetRepository.findByUserIdInOrderByCreatedAtDesc(userIds, pageable)

        return TweetPageResponse(
            content = tweetsPage.content.map { TweetResponse.from(it) },
            page = tweetsPage.number,
            size = tweetsPage.size,
            totalElements = tweetsPage.totalElements,
            totalPages = tweetsPage.totalPages
        )
    }

    @Transactional
    fun deleteTweet(id: Long, userId: Long) {
        val tweet = tweetRepository.findById(id)
            .orElseThrow { TweetNotFoundException(id) }

        if (tweet.userId != userId) {
            throw UnauthorizedAccessException("You are not authorized to delete this tweet")
        }

        tweetRepository.delete(tweet)
    }
}
