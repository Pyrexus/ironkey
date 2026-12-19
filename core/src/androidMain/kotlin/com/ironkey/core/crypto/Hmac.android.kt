package com.ironkey.core.crypto

import com.ironkey.core.model.OtpAlgorithm
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

actual object Hmac {
    actual fun compute(
        algorithm: OtpAlgorithm,
        key: ByteArray,
        message: ByteArray,
    ): ByteArray {
        val jcaName = when (algorithm) {
            OtpAlgorithm.SHA1 -> "HmacSHA1"
            OtpAlgorithm.SHA256 -> "HmacSHA256"
            OtpAlgorithm.SHA512 -> "HmacSHA512"
        }
        val mac = Mac.getInstance(jcaName)
        mac.init(SecretKeySpec(key, jcaName))
        return mac.doFinal(message)
    }
}
