package com.x.dt.entity

import jakarta.persistence.*
import java.io.Serializable
import java.time.LocalDateTime

@Entity
@Table(
    name = "follows",
    indexes = [
        Index(name = "idx_follower", columnList = "follower_id"),
        Index(name = "idx_followee", columnList = "followee_id")
    ]
)
@IdClass(FollowId::class)
data class Follow(
    @Id
    @Column(name = "follower_id")
    val followerId: Long,

    @Id
    @Column(name = "followee_id")
    val followeeId: Long,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Embeddable
data class FollowId(
    val followerId: Long = 0,
    val followeeId: Long = 0
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}
