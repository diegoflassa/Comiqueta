package dev.diegoflassa.comiqueta.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions

/**
 * What the library search matches: the title and the author of one comic. [filePath] is the comic's address as a
 * string and only links a row back to `comics`: it is declared not indexed, so no word of it - `content`, `com`,
 * `android`, `tree` - matches a search. The file name is not here: it is the title plus the extension, and the
 * extension would match every comic of its type.
 *
 * The `unicode61` tokenizer folds case and accents in every script, so "ação", "AÇÃO" and "acao" are one word. The
 * default one folds ASCII only.
 */
@Entity(tableName = "comics_fts")
@Fts4(notIndexed = ["file_path"], tokenizer = FtsOptions.TOKENIZER_UNICODE61)
data class ComicFtsEntity(
    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "title")
    val title: String?,

    @ColumnInfo(name = "author")
    val author: String?
    // Note: FTS tables have an implicit 'rowid' INTEGER PRIMARY KEY.
    // The fields defined here become the columns of the FTS table.
)
