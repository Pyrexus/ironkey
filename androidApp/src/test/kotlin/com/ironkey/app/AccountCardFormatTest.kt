package com.ironkey.app

import com.ironkey.app.ui.components.timerUrgencyFraction
import com.ironkey.core.otp.OtpGenerator
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountCardFormatTest {
    @Test
    fun formatsSixDigitOtpCodeWithSpace() {
        assertEquals("482 910", OtpGenerator.formatCode("482910"))
    }

    @Test
    fun timerUrgencyFadesBetweenTenAndFiveSeconds() {
        assertEquals(0f, timerUrgencyFraction(30f), 0.001f)
        assertEquals(0f, timerUrgencyFraction(10f), 0.001f)
        assertEquals(0.5f, timerUrgencyFraction(7.5f), 0.001f)
        assertEquals(1f, timerUrgencyFraction(5f), 0.001f)
        assertEquals(1f, timerUrgencyFraction(2f), 0.001f)
        assertEquals(1f, timerUrgencyFraction(0f), 0.001f)
    }
}
