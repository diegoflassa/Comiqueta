package dev.diegoflassa.comiqueta.core.domain.model

/** How the reader lays a comic's pages out, as the user chose it. */
enum class ReadingMode {
    /** One page at a time. */
    SINGLE,

    /** Two pages side by side. */
    DOUBLE,

    /** Two pages where the window has room for them, one otherwise. */
    AUTOMATIC,

    /** Every page in one strip, scrolled down. */
    WEBTOON
}
