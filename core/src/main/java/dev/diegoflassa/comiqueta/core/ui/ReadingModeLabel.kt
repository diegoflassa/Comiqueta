package dev.diegoflassa.comiqueta.core.ui

import androidx.annotation.StringRes
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode

/** The mode's name, the same in Settings and in the reader's menu. */
@get:StringRes
val ReadingMode.label: Int
    get() = when (this) {
        ReadingMode.SINGLE -> R.string.common_reading_mode_single
        ReadingMode.DOUBLE -> R.string.common_reading_mode_double
        ReadingMode.AUTOMATIC -> R.string.common_reading_mode_automatic
        ReadingMode.WEBTOON -> R.string.common_reading_mode_webtoon
    }
