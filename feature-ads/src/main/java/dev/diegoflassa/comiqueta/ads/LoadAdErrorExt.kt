package dev.diegoflassa.comiqueta.ads

import com.google.android.gms.ads.LoadAdError
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction

/** A failed load for the log: the code and domain diagnose it in every build, the SDK's free text is debug-only. */
internal fun LoadAdError.toLogFields(): String =
    "code=$code domain=$domain error=${LogRedaction.text(message)}"
