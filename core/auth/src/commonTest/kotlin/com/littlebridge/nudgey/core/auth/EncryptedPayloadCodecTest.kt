package com.littlebridge.nudgey.core.auth

import com.littlebridge.nudgey.core.auth.session.EncryptedPayloadCodec
import com.littlebridge.nudgey.core.auth.session.StringCipher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EncryptedPayloadCodecTest {

    private val decodeStrict: (String) -> String? =
        { value -> value.takeIf { !it.startsWith("v1:") } }

    @Test
    fun `seal and open round trip`() {
        val codec = EncryptedPayloadCodec(FakeCipher(), encode = { it }, decode = decodeStrict)

        val sealed = codec.seal("secret-token")

        assertTrue(codec.isEncrypted(sealed))
        assertEquals("secret-token", codec.open(sealed))
    }

    @Test
    fun `legacy plaintext values are still readable`() {
        val codec = EncryptedPayloadCodec(FakeCipher(), encode = { it }, decode = decodeStrict)

        assertEquals("legacy-json", codec.open("legacy-json"))
        assertTrue(!codec.isEncrypted("legacy-json"))
    }

    @Test
    fun `corrupt encrypted values fail closed`() {
        val codec = EncryptedPayloadCodec(FakeCipher(), encode = { it }, decode = decodeStrict)

        assertNull(codec.open("v1:not-valid-base64"))
    }

    @Test
    fun `keys are bound to the payload prefix`() {
        val cipher = FakeCipher()
        val first = EncryptedPayloadCodec(cipher, encode = { it }, decode = decodeStrict)
        val second = EncryptedPayloadCodec(
            object : StringCipher {
                override fun encrypt(plaintext: String): String = "other:$plaintext"
                override fun decrypt(ciphertext: String): String = throw IllegalStateException("wrong key")
            },
            encode = { it },
            decode = decodeStrict,
        )

        val sealed = first.seal("token")
        assertNull(second.open(sealed))
    }

    private class FakeCipher : StringCipher {
        override fun encrypt(plaintext: String): String = "v1:" + plaintext.reversed()

        override fun decrypt(ciphertext: String): String {
            require(ciphertext.startsWith("v1:"))
            val body = ciphertext.removePrefix("v1:")
            require(body != "not-valid-base64")
            return body.reversed()
        }
    }
}
