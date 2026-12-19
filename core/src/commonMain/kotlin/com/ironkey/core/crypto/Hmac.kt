package com.ironkey.core.crypto

import com.ironkey.core.model.OtpAlgorithm

/**
 * RFC 2104 HMAC implementation.
 */
expect object Hmac {
    fun compute(algorithm: OtpAlgorithm, key: ByteArray, message: ByteArray): ByteArray
}
