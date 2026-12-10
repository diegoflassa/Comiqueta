package dev.diegoflassa.comiqueta.core.domain.usecase.folder

/**
 * Interface para o caso de uso de remover uma URI de pasta de quadrinhos monitorada.
 * Define o contrato público do caso de uso.
 */
interface IRemoveMonitoredFolderUseCase {
    /**
     * Deixa de monitorar a pasta, liberando o acesso mantido sobre ela.
     *
     * @param folderUri A URI da pasta, como texto.
     * @return true se o acesso foi liberado, false caso contrário.
     */
    operator fun invoke(folderUri: String): Boolean
}
