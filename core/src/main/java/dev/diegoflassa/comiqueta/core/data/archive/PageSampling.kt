package dev.diegoflassa.comiqueta.core.data.archive

import kotlin.math.sqrt

/** The one downsampling rule for decoding a page smaller than it is stored. */
object PageSampling {

    /**
     * The most pixels a page is decoded or drawn with. Android refuses to draw a bitmap over 100 MB and closes the app;
     * at 4 bytes a pixel this is 96 MB. Only a page larger than any screen can show is sampled for it.
     */
    const val MAX_PAGE_PIXELS = 24_000_000L

    /** How many screen widths a page is drawn or kept across, so it stays sharp when it is zoomed in on. */
    private const val SCREEN_WIDTHS = 2

    /** An image is scaled only when that takes off a tenth of its width or more: less saves little and blurs it. */
    private const val WORTH_SCALING = 1.1

    /**
     * How an image is decoded: sampled by [sample], which leaves it [sampledWidth] wide, then scaled down to [width]
     * when that is smaller.
     */
    data class ImageSize(val sample: Int, val sampledWidth: Int, val width: Int)

    /**
     * How to decode a [width] x [height] page. With no [targetWidth] it is for reading: a scan can be several times
     * larger than the screen, so its shorter side - the width of a page, the height of a spread - is kept across twice
     * the [screenWidth] at most, and its pixels within [MAX_PAGE_PIXELS]. It is never made larger.
     */
    fun imageSize(width: Int, height: Int, screenWidth: Int, targetWidth: Int? = null): ImageSize {
        if (width <= 0 || height <= 0) return ImageSize(sample = 1, sampledWidth = width, width = width)
        val shortSide = minOf(width, height)
        val limit = screenWidth * SCREEN_WIDTHS
        val wanted = when {
            targetWidth != null && targetWidth > 0 -> minOf(width, targetWidth)
            shortSide > limit -> (width.toLong() * limit / shortSide).toInt()
            else -> width
        }
        val sample = withinPixelLimit(width, height, inSampleSize(width, height, wanted))
        val sampledWidth = width / sample
        return ImageSize(sample, sampledWidth, if (sampledWidth > wanted * WORTH_SCALING) wanted else sampledWidth)
    }

    /**
     * The smallest power-of-two sample, from [sample] up, that keeps a [width] x [height] page within
     * [MAX_PAGE_PIXELS].
     */
    fun withinPixelLimit(width: Int, height: Int, sample: Int = 1): Int {
        var limited = sample
        while ((width.toLong() / limited) * (height.toLong() / limited) > MAX_PAGE_PIXELS) limited *= 2
        return limited
    }

    /**
     * The pixels a PDF page is drawn with. A PDF page's own [width] and [height] are points, about 600 across on any
     * paper, so drawn at that size it is a blur on a phone. With no [targetWidth] it is drawn for reading: across
     * twice the [screenWidth], or at its own size when that is larger, and always within [MAX_PAGE_PIXELS]. A
     * [targetWidth] only makes it smaller.
     */
    fun pdfPageSize(width: Int, height: Int, screenWidth: Int, targetWidth: Int? = null): Pair<Int, Int> {
        val wanted = if (targetWidth != null) minOf(width, targetWidth) else maxOf(width, screenWidth * SCREEN_WIDTHS)
        val scale = wanted.toDouble() / width
        val limit = sqrt(MAX_PAGE_PIXELS / (width.toDouble() * height))
        val fitting = minOf(scale, limit)
        return (width * fitting).toInt().coerceAtLeast(1) to (height * fitting).toInt().coerceAtLeast(1)
    }

    /**
     * The largest power-of-two `BitmapFactory.Options.inSampleSize` that still decodes a [width] x [height]
     * page at least [reqWidth] wide and, when [reqHeight] is given, at least [reqHeight] tall - so the result
     * is scaled down to its target, never up. A target that is not positive asks for no downsampling.
     */
    fun inSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int? = null): Int {
        if (reqWidth <= 0 || (reqHeight != null && reqHeight <= 0)) return 1
        var sample = 1
        if (reqHeight == null) {
            if (width > reqWidth) {
                val halfWidth = width / 2
                while (halfWidth / sample >= reqWidth) sample *= 2
            }
        } else if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / sample >= reqHeight && halfWidth / sample >= reqWidth) sample *= 2
        }
        return sample
    }
}
