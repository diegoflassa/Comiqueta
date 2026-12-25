package dev.diegoflassa.comiqueta.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.diegoflassa.comiqueta.core.data.preferences.AppPreferencesRepository
import dev.diegoflassa.comiqueta.core.data.preferences.PrivacyPreferencesRepository
import dev.diegoflassa.comiqueta.core.data.preferences.ViewerPreferencesRepository
import dev.diegoflassa.comiqueta.core.data.repository.CategoryRepository
import dev.diegoflassa.comiqueta.core.data.repository.ComicsFolderRepository
import dev.diegoflassa.comiqueta.core.data.repository.ComicsRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import dev.diegoflassa.comiqueta.core.domain.repository.ICategoryRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoriesModule {

    @Binds
    @Singleton
    abstract fun bindComicsRepository(comicsRepository: ComicsRepository): IComicsRepository

    @Binds
    @Singleton
    abstract fun bindComicsFolderRepository(comicsFolderRepository: ComicsFolderRepository): IComicsFolderRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(categoryRepository: CategoryRepository): ICategoryRepository

    @Binds
    @Singleton
    abstract fun bindViewerPreferencesRepository(
        viewerPreferencesRepository: ViewerPreferencesRepository
    ): IViewerPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPrivacyPreferencesRepository(
        privacyPreferencesRepository: PrivacyPreferencesRepository
    ): IPrivacyPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(appPreferencesRepository: AppPreferencesRepository): IAppPreferencesRepository
}
