package com.x.dt.repository

import com.x.dt.entity.Follow
import com.x.dt.entity.FollowId
import com.x.dt.entity.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface FollowRepository : JpaRepository<Follow, FollowId> {

    fun existsByFollowerIdAndFolloweeId(followerId: Long, followeeId: Long): Boolean

    fun findByFollowerIdAndFolloweeId(followerId: Long, followeeId: Long): Follow?

    fun countByFolloweeId(userId: Long): Int

    fun countByFollowerId(userId: Long): Int

    @Query("""
        SELECT u FROM User u
        INNER JOIN Follow f ON u.id = f.followerId
        WHERE f.followeeId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun findFollowersByFolloweeId(@Param("userId") userId: Long, pageable: Pageable): Page<User>

    @Query("""
        SELECT u FROM User u
        INNER JOIN Follow f ON u.id = f.followeeId
        WHERE f.followerId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun findFolloweesByFollowerId(@Param("userId") userId: Long, pageable: Pageable): Page<User>
}
