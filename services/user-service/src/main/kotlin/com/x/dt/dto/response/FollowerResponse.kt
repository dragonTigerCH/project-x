package com.x.dt.dto.response

import com.x.dt.entity.User

data class FollowerResponse(
    val id: Long,
    val username: String,
    val email: String,
    val bio: String?,
    val profilePictureUrl: String?
) {
    companion object {
        fun from(user: User) = FollowerResponse(
            id = user.id,
            username = user.username,
            email = user.email,
            bio = user.bio,
            profilePictureUrl = user.profilePictureUrl
        )
    }
}
