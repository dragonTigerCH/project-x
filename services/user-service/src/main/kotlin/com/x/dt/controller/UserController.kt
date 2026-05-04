package com.x.dt.controller

import com.x.dt.dto.request.CreateUserRequest
import com.x.dt.dto.request.FollowRequest
import com.x.dt.dto.request.UpdateUserRequest
import com.x.dt.dto.response.FollowerResponse
import com.x.dt.dto.response.PageResponse
import com.x.dt.dto.response.UserProfileResponse
import com.x.dt.dto.response.UserResponse
import com.x.dt.service.UserService
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping
    fun createUser(
        @Valid @RequestBody request: CreateUserRequest
    ): ResponseEntity<UserResponse> {
        val response = userService.createUser(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping("/{userId}")
    fun getUserById(
        @PathVariable userId: Long
    ): ResponseEntity<UserProfileResponse> {
        val response = userService.getUserById(userId)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{userId}")
    fun updateUser(
        @PathVariable userId: Long,
        @Valid @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        val response = userService.updateUser(userId, request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/{userId}/follow")
    fun followUser(
        @PathVariable userId: Long,
        @Valid @RequestBody request: FollowRequest
    ): ResponseEntity<Map<String, String>> {
        userService.followUser(userId, request.followeeId)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapOf("message" to "Successfully followed user"))
    }

    @DeleteMapping("/{userId}/follow/{followeeId}")
    fun unfollowUser(
        @PathVariable userId: Long,
        @PathVariable followeeId: Long
    ): ResponseEntity<Void> {
        userService.unfollowUser(userId, followeeId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{userId}/followers")
    fun getFollowers(
        @PathVariable userId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<PageResponse<FollowerResponse>> {
        val pageable = PageRequest.of(page, size)
        val response = userService.getFollowers(userId, pageable)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{userId}/following")
    fun getFollowing(
        @PathVariable userId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<PageResponse<FollowerResponse>> {
        val pageable = PageRequest.of(page, size)
        val response = userService.getFollowing(userId, pageable)
        return ResponseEntity.ok(response)
    }
}
