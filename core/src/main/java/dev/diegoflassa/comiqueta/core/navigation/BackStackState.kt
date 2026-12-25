package dev.diegoflassa.comiqueta.core.navigation

import android.os.Bundle
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import kotlinx.serialization.Serializable

@Serializable
private data class SavedBackStack(val screens: List<Screen>)

/** The back stack in the form an Activity's saved state can hold. */
fun List<Screen>.toSavedState(): Bundle = encodeToSavedState(SavedBackStack(this))

/** The back stack [toSavedState] made. Throws when this is not one, as after an update that dropped a screen. */
fun Bundle.toBackStack(): List<Screen> = decodeFromSavedState<SavedBackStack>(this).screens
