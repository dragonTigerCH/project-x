package com.x.timeline.service

import com.x.timeline.client.TweetServiceClient
import com.x.timeline.client.UserServiceClient
import com.x.timeline.dto.TimelineItemDto
import com.x.timeline.dto.TimelineResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Service

@Service
class TimelineService(
    private val userServiceClient: UserServiceClient,
    private val tweetServiceClient: TweetServiceClient
) {
    suspend fun getTimeline(userId: Long, page: Int = 0, size: Int = 20): TimelineResponse = coroutineScope {
        // 1. Get following users (병렬 실행 가능)
        val followingUsersDeferred = async { userServiceClient.getFollowingUsers(userId) }

        val followingUsers = followingUsersDeferred.await()
        val followingUserIds = followingUsers.map { it.id }

        if (followingUserIds.isEmpty()) {
            return@coroutineScope TimelineResponse(
                items = emptyList(),
                page = page,
                size = size,
                totalElements = 0,
                totalPages = 0
            )
        }

        // 2. Get tweets from following users
        val tweetsPage = tweetServiceClient.getTimelineTweets(followingUserIds, page, size)

        // 3. Fetch user profiles for each tweet's author
        val tweets = tweetsPage.content
        val authorIds = tweets.map { it.userId }.distinct()

        val authors = authorIds.mapNotNull { authorId ->
            async { userServiceClient.getUserById(authorId) }.await()
        }.associateBy { it.id }

        // 4. Combine tweets with author info
        val timelineItems = tweets.mapNotNull { tweet ->
            authors[tweet.userId]?.let { author ->
                TimelineItemDto(tweet = tweet, author = author)
            }
        }

        TimelineResponse(
            items = timelineItems,
            page = tweetsPage.page,
            size = tweetsPage.size,
            totalElements = tweetsPage.totalElements,
            totalPages = tweetsPage.totalPages
        )
    }
}
