package com.x.dt.service

import com.x.dt.dto.request.CreateUserRequest
import com.x.dt.dto.request.UpdateUserRequest
import com.x.dt.dto.response.FollowerResponse
import com.x.dt.dto.response.PageResponse
import com.x.dt.dto.response.UserProfileResponse
import com.x.dt.dto.response.UserResponse
import com.x.dt.entity.Follow
import com.x.dt.entity.User
import com.x.dt.exception.*
import com.x.dt.repository.FollowRepository
import com.x.dt.repository.UserRepository
import com.x.dt.util.PasswordUtil
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
    private val followRepository: FollowRepository
) {

    @Transactional
    fun createUser(request: CreateUserRequest): UserResponse {
        // 1. 중복 체크
        if (userRepository.existsByUsername(request.username)) {
            throw DuplicateUsernameException(request.username)
        }
        if (userRepository.existsByEmail(request.email)) {
            throw DuplicateEmailException(request.email)
        }

        // 2. 비밀번호 해싱
        val passwordHash = PasswordUtil.hashPassword(request.password)

        // 3. User 생성
        val user = User(
            username = request.username,
            email = request.email,
            passwordHash = passwordHash,
            bio = request.bio,
            location = request.location,
            website = request.website
        )

        val savedUser = userRepository.save(user)
        return UserResponse.from(savedUser)
    }

    fun getUserById(userId: Long): UserProfileResponse {
        val user = userRepository.findByIdOrNull(userId)
            ?: throw UserNotFoundException(userId)

        val followerCount = followRepository.countByFolloweeId(userId)
        val followingCount = followRepository.countByFollowerId(userId)

        return UserProfileResponse.from(user, followerCount, followingCount)
    }

    @Transactional
    fun updateUser(userId: Long, request: UpdateUserRequest): UserResponse {
        val user = userRepository.findByIdOrNull(userId)
            ?: throw UserNotFoundException(userId)

        // Kotlin data class는 불변이므로 copy 사용
        val updatedUser = user.copy(
            bio = request.bio ?: user.bio,
            location = request.location ?: user.location,
            website = request.website ?: user.website,
            profilePictureUrl = request.profilePictureUrl ?: user.profilePictureUrl
        )

        val savedUser = userRepository.save(updatedUser)
        return UserResponse.from(savedUser)
    }

    @Transactional
    fun followUser(followerId: Long, followeeId: Long) {
        // 1. 자기 자신 팔로우 체크
        if (followerId == followeeId) {
            throw SelfFollowException()
        }

        // 2. 사용자 존재 체크
        if (!userRepository.existsById(followerId)) {
            throw UserNotFoundException(followerId)
        }
        if (!userRepository.existsById(followeeId)) {
            throw UserNotFoundException(followeeId)
        }

        // 3. 중복 팔로우 체크
        if (followRepository.existsByFollowerIdAndFolloweeId(followerId, followeeId)) {
            throw AlreadyFollowingException()
        }

        // 4. Follow 생성
        val follow = Follow(
            followerId = followerId,
            followeeId = followeeId
        )
        followRepository.save(follow)
    }

    @Transactional
    fun unfollowUser(followerId: Long, followeeId: Long) {
        val follow = followRepository.findByFollowerIdAndFolloweeId(followerId, followeeId)
            ?: throw NotFollowingException()

        followRepository.delete(follow)
    }

    fun getFollowers(userId: Long, pageable: Pageable): PageResponse<FollowerResponse> {
        // userId를 팔로우하는 사람들
        val followersPage = followRepository.findFollowersByFolloweeId(userId, pageable)
        return PageResponse.from(followersPage, FollowerResponse::from)
    }

    fun getFollowing(userId: Long, pageable: Pageable): PageResponse<FollowerResponse> {
        // userId가 팔로우하는 사람들
        val followingPage = followRepository.findFolloweesByFollowerId(userId, pageable)
        return PageResponse.from(followingPage, FollowerResponse::from)
    }
}
