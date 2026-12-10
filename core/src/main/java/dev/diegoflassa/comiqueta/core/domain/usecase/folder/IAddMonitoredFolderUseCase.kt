package dev.diegoflassa.comiqueta.core.domain.usecase.folder

/**
 * Interface para o caso de uso de adicionar uma nova URI de pasta de quadrinhos monitorada.
 * Define o contrato público do caso de uso.
 */
interface IAddMonitoredFolderUseCase {
    /**
     * Mantém o acesso à pasta escolhida no seletor, para que ela seja monitorada.
     *
     * @param folderUri A URI da pasta, como texto.
     * @return true se o acesso foi mantido, false caso contrário.
     */
    operator fun invoke(folderUri: String): Boolean
}
