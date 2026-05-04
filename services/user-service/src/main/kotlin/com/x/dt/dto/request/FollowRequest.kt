package com.x.dt.dto.request

import jakarta.validation.constraints.NotNull

data class FollowRequest(
    @field:NotNull(message = "Followee ID is required")
    val followeeId: Long
)
