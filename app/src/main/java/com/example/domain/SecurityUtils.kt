package com.example.domain

import java.security.MessageDigest
import java.util.UUID

object SecurityUtils {
    private const val SALT_PREFIX = "ETH_STUDENT_HUB_V1_SALT_"

    /**
     * Never store passwords in plain text.
     * Computes a salted SHA-256 cryptographic digest of the user's password.
     */
    fun hashPassword(rawPassword: String): String {
        val salted = "$SALT_PREFIX${rawPassword.trim()}"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(salted.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(rawPassword: String, storedHash: String): Boolean {
        return hashPassword(rawPassword) == storedHash
    }

    fun validateEmailOrPhone(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.length < 5) return false
        val isEmail = trimmed.contains("@") && trimmed.contains(".")
        val isEthPhone = trimmed.matches(Regex("^(\\+251|0)?[79]\\d{8}$"))
        return isEmail || isEthPhone
    }

    fun validatePasswordStrength(password: String): String? {
        if (password.length < 6) return "Password must be at least 6 characters long."
        return null
    }

    fun generateVerifiedTxReference(provider: String): String {
        val prefix = if (provider.contains("Telebirr", ignoreCase = true)) "TLB" else "CBE"
        val randomCode = UUID.randomUUID().toString().uppercase().replace("-", "").take(8)
        return "$prefix-ETH-$randomCode"
    }
}
