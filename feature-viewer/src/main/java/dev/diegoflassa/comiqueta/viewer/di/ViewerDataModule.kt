package dev.diegoflassa.comiqueta.viewer.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.data.IDecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.IGetComicInfoUseCase

@Module
@InstallIn(ViewModelComponent::class)
abstract class ViewerDataModule {

    @Binds
    @ViewModelScoped
    abstract fun bindGetComicInfoUseCase(
        getComicInfoUseCase: GetComicInfoUseCase
    ): IGetComicInfoUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindDecodeComicPageUseCase(
        decodeComicPageUseCase: DecodeComicPageUseCase
    ): IDecodeComicPageUseCase
}
