package com.x.dt.util

import java.security.MessageDigest

object PasswordUtil {
    /**
     * 간단한 SHA-256 해싱 (Phase 1용)
     * Phase 2에서 BCrypt 등으로 교체 예정
     */
    fun hashPassword(password: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, hashedPassword: String): Boolean {
        return hashPassword(password) == hashedPassword
    }
}
