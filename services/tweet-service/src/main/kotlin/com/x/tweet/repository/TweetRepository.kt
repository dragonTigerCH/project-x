package com.x.tweet.repository

import com.x.tweet.entity.Tweet
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TweetRepository : JpaRepository<Tweet, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: Long, pageable: Pageable): Page<Tweet>
    fun findByUserIdInOrderByCreatedAtDesc(userIds: List<Long>, pageable: Pageable): Page<Tweet>
}
