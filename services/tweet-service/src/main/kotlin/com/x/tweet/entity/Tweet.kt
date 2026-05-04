package com.x.tweet.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "tweets")
data class Tweet(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val userId: Long,

    @Column(nullable = false, length = 280)
    val content: String,

    @Column(length = 500)
    val mediaUrl: String? = null,

    @Column(length = 100)
    val location: String? = null,

    @Column(nullable = false)
    var likeCount: Int = 0,

    @Column(nullable = false)
    var retweetCount: Int = 0,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
