package com.x.tweet.exception

class TweetNotFoundException(id: Long) : RuntimeException("Tweet not found with id: $id")
class UnauthorizedAccessException(message: String) : RuntimeException(message)
