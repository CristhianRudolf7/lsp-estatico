package pe.uncp.senas.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSecurityTest {

    @Test
    fun dniValidationAcceptsExactlyEightDigits() {
        assertNull(AuthValidator.validateDni("12345678"))
        assertNull(AuthValidator.validateDni("  00123456  "))
        assertNotNull(AuthValidator.validateDni(""))
        assertNotNull(AuthValidator.validateDni("1234567"))
        assertNotNull(AuthValidator.validateDni("123456789"))
        assertNotNull(AuthValidator.validateDni("1234567A"))
        assertNotNull(AuthValidator.validateDni("1234-567"))
    }

    @Test
    fun nameAndPasswordValidation() {
        assertNull(AuthValidator.validateFullName("Ana Torres"))
        assertNotNull(AuthValidator.validateFullName("A"))
        assertNotNull(AuthValidator.validateFullName("   "))

        assertNull(AuthValidator.validatePassword("secreto1"))
        assertNotNull(AuthValidator.validatePassword("12345"))
        assertNull(AuthValidator.validateConfirmPassword("secreto1", "secreto1"))
        assertNotNull(AuthValidator.validateConfirmPassword("secreto1", "secreto2"))
    }

    @Test
    fun passwordHasherUsesUniqueSaltsAndVerifiesCorrectly() {
        val h1 = PasswordHasher.hash("MiClave2026")
        val h2 = PasswordHasher.hash("MiClave2026")

        assertNotEquals(h1.salt, h2.salt)
        assertNotEquals(h1.hash, h2.hash)
        assertNotEquals("MiClave2026", h1.hash)

        assertTrue(PasswordHasher.verify("MiClave2026", h1.hash, h1.salt))
        assertTrue(PasswordHasher.verify("MiClave2026", h2.hash, h2.salt))
        assertFalse(PasswordHasher.verify("OtraClave", h1.hash, h1.salt))
        assertFalse(PasswordHasher.verify("MiClave2026", "invalid-base64!!!", h1.salt))
    }

    @Test
    fun dniNormalizationTrimsWhitespace() {
        assertEquals("70123456", AuthValidator.normalizeDni(" 70123456 "))
    }
}
