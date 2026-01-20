package io.dev.data

import com.google.common.truth.Truth.assertThat
import io.dev.data.security.PasswordHasher
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `same password with same salt produces same hash`() {
        val salt = PasswordHasher.createSalt()
        val pass = "testing123".toCharArray()

        val h1 = PasswordHasher.hash(pass, salt)
        val h2 = PasswordHasher.hash("testing123".toCharArray(), salt)

        assertThat(PasswordHasher.toB64(h1)).isEqualTo(PasswordHasher.toB64(h2))
    }

    @Test
    fun `same password with different salt produces different hash`() {
        val salt1 = PasswordHasher.createSalt()
        val salt2 = PasswordHasher.createSalt()

        val h1 = PasswordHasher.hash("testing123".toCharArray(), salt1)
        val h2 = PasswordHasher.hash("testing123".toCharArray(), salt2)

        assertThat(PasswordHasher.toB64(h1)).isNotEqualTo(PasswordHasher.toB64(h2))
    }
}