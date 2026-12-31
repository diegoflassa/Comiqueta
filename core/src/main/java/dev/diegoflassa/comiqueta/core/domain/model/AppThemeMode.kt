package dev.diegoflassa.comiqueta.core.domain.model

/** The theme the app is drawn in: the phone's own, or the one the user chose. */
enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    fun isDark(isPhoneDark: Boolean): Boolean = when (this) {
        SYSTEM -> isPhoneDark
        LIGHT -> false
        DARK -> true
    }
}
