package io.dev.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.dev.data.local.datasource.WeatherLocalDataSourceImpl
import io.dev.data.remote.datasource.ApiKeyProvider
import io.dev.data.remote.datasource.ApiKeyProviderImpl
import io.dev.data.remote.datasource.AuthLocalDataSourceImpl
import io.dev.data.remote.datasource.WeatherRemoteDataSourceImpl
import io.dev.data.repository.AuthRepositoryImpl
import io.dev.data.repository.WeatherRepositoryImpl
import io.dev.domain.datasource.WeatherLocalDataSource
import io.dev.domain.datasource.WeatherRemoteDataSource
import io.dev.domain.repository.WeatherRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds
    @Singleton
    abstract fun bindApiKeyProvider(
        apiKeyProviderImpl: ApiKeyProviderImpl
    ): ApiKeyProvider

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(impl: WeatherRemoteDataSourceImpl): WeatherRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLocalDataSource(impl: WeatherLocalDataSourceImpl): WeatherLocalDataSource

    @Binds
    @Singleton
    abstract fun bindRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindAuthLocalDataSource(
        impl: AuthLocalDataSourceImpl
    ): io.dev.domain.datasource.AuthLocalDataSource

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): io.dev.domain.repository.AuthRepository
}