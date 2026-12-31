package dev.diegoflassa.comiqueta.settings.ui.components

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode

/** The theme in use, and where a new choice goes. */
internal data class ThemeChoice(val mode: AppThemeMode = AppThemeMode.SYSTEM, val onChange: (AppThemeMode) -> Unit = {})
