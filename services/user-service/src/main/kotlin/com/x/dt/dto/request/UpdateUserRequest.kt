package com.x.dt.dto.request

import jakarta.validation.constraints.Size

data class UpdateUserRequest(
    @field:Size(max = 160, message = "Bio must not exceed 160 characters")
    val bio: String? = null,

    @field:Size(max = 100, message = "Location must not exceed 100 characters")
    val location: String? = null,

    @field:Size(max = 200, message = "Website must not exceed 200 characters")
    val website: String? = null,

    @field:Size(max = 500, message = "Profile picture URL must not exceed 500 characters")
    val profilePictureUrl: String? = null
)
