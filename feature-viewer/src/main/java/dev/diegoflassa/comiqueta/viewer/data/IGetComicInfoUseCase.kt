package dev.diegoflassa.comiqueta.viewer.data

import android.net.Uri
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo

/**
 * The title, page list and file type of a comic file, for the viewer's ViewModel. It lives in the viewer's data layer,
 * not a domain package, because it opens the file through its content [Uri].
 */
interface IGetComicInfoUseCase {
    /**
     * Retorna informações sobre um arquivo de quadrinho, como título, contagem de páginas e tipo de arquivo.
     *
     * @param uri A URI do arquivo do quadrinho.
     * @return Um objeto [ComicInfo] contendo os detalhes do quadrinho.
     * @throws java.io.IOException se o arquivo não puder ser acessado ou o tipo de arquivo não for suportado.
     */
    suspend operator fun invoke(uri: Uri): ComicInfo
}
