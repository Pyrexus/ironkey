package com.ironkey.core.encoding

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Base32Test {
    @Test
    fun `RFC 4648 Base32 test vectors`() {
        val vectors =
            listOf(
            "" to "",
            "f" to "MY======",
            "fo" to "MZXQ====",
            "foo" to "MZXW6===",
            "foob" to "MZXW6YQ=",
            "fooba" to "MZXW6YTB",
            "foobar" to "MZXW6YTBOI======",
        )
        for ((plain, encoded) in vectors) {
            assertEquals(encoded, Base32.encode(plain.encodeToByteArray(), pad = true))
            assertContentEquals(plain.encodeToByteArray(), Base32.decode(encoded))
        }
    }

    @Test
    fun `decode ignores spaces hyphens and lowercase`() {
        val decoded = Base32.decode("jbsw y3dp-ehpk 3pxp")
        assertEquals("Hello!", decoded.decodeToString())
    }

    @Test
    fun `decode rejects invalid characters`() {
        assertFailsWith<IllegalArgumentException> {
            Base32.decode("INVALID189!")
        }
    }
}
