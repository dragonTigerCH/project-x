package com.x.dt.dto.response

import com.x.dt.entity.User
import java.time.LocalDateTime

data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val location: String?,
    val website: String?,
    val profilePictureUrl: String?,
    val createdAt: LocalDateTime
) {
    companion object {
        fun from(user: User) = UserResponse(
            id = user.id,
            username = user.username,
            email = user.email,
            bio = user.bio,
            location = user.location,
            website = user.website,
            profilePictureUrl = user.profilePictureUrl,
            createdAt = user.createdAt
        )
    }
}
