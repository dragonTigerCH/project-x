package com.x.dt.exception

class UserNotFoundException(userId: Long) :
    RuntimeException("User not found with id: $userId")

class DuplicateUsernameException(username: String) :
    RuntimeException("Username already exists: $username")

class DuplicateEmailException(email: String) :
    RuntimeException("Email already exists: $email")

class SelfFollowException :
    RuntimeException("Cannot follow yourself")

class AlreadyFollowingException :
    RuntimeException("Already following this user")

class NotFollowingException :
    RuntimeException("Not following this user")
