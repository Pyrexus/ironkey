package com.ironkey.app

import com.ironkey.core.otp.OtpGenerator
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountCardFormatTest {

    @Test
    fun `formats 6-digit OTP code with space`() {
        assertEquals("482 910", OtpGenerator.formatCode("482910"))
    }
}
