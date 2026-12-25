package dev.diegoflassa.comiqueta.core.domain.usecase.folder

/** What became of a folder the user picked. */
enum class AddFolderResult {
    ADDED,

    /** It lies inside a folder that is monitored already, so its comics are in the library. */
    ALREADY_INCLUDED,

    /** The system did not let the app keep its access. */
    REFUSED
}
