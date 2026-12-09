package dev.diegoflassa.comiqueta.core.data.archive

/** The one downsampling rule for decoding a page smaller than it is stored. */
object PageSampling {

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
