package pe.uncp.senas.security

/**
 * Pure validation rules for Peruvian DNI (8 numeric digits) and password authentication.
 */
object AuthValidator {
    private val DNI_REGEX = Regex("^\\d{8}$")

    fun normalizeDni(raw: String): String = raw.trim()

    fun validateDni(raw: String): String? {
        val dni = normalizeDni(raw)
        if (dni.isEmpty()) return "Ingresa tu DNI."
        if (!DNI_REGEX.matches(dni)) return "El DNI debe tener exactamente 8 dígitos numéricos."
        return null
    }

    fun validateFullName(raw: String): String? {
        val name = raw.trim()
        if (name.length < 2) return "Ingresa tu nombre completo (mínimo 2 caracteres)."
        if (name.length > 60) return "El nombre no puede superar los 60 caracteres."
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.length < 6) return "La contraseña debe tener al menos 6 caracteres."
        if (password.length > 72) return "La contraseña es demasiado larga."
        return null
    }

    fun validateConfirmPassword(password: String, confirm: String): String? {
        if (confirm != password) return "Las contraseñas no coinciden."
        return null
    }
}
