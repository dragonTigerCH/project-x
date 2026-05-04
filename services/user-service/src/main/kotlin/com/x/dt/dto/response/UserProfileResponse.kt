package com.x.dt.dto.response

import com.x.dt.entity.User
import java.time.LocalDateTime

data class UserProfileResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val location: String?,
    val website: String?,
    val profilePictureUrl: String?,
    val followerCount: Int,
    val followingCount: Int,
    val createdAt: LocalDateTime
) {
    companion object {
        fun from(user: User, followerCount: Int, followingCount: Int) = UserProfileResponse(
            id = user.id,
            username = user.username,
            email = user.email,
            bio = user.bio,
            location = user.location,
            website = user.website,
            profilePictureUrl = user.profilePictureUrl,
            followerCount = followerCount,
            followingCount = followingCount,
            createdAt = user.createdAt
        )
    }
}
