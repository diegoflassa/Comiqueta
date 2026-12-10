package dev.diegoflassa.comiqueta.settings.ui.permission

import android.app.Activity
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

/**
 * Each relevant OS permission's row on the Settings screen: granted, and whether to show a rationale. It lives in the
 * UI layer, not a domain package, because the rationale is only knowable from an [Activity].
 */
interface IRefreshPermissionDisplayStatusUseCase {
    /**
     * Retorna um mapa do nome da permissão para seu [PermissionDisplayStatus] correspondente.
     *
     * @param activity A Activity atual, usada para verificar o status da permissão.
     * @return Um mapa onde a chave é o nome da permissão (String) e o valor é o [PermissionDisplayStatus].
     */
    operator fun invoke(activity: Activity): Map<String, PermissionDisplayStatus>
}
