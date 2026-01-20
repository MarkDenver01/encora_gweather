package io.dev.gcash_weather_app.di

import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import io.dev.domain.qualifier.OpenWeatherApiKey
import io.dev.gcash_weather_app.BuildConfig

@Module
@InstallIn(SingletonComponent::class)
object ApiKeyModule {
    @Provides
    @Singleton
    @OpenWeatherApiKey
    fun provideOpenWeatherApiKey(): String {
        val key = BuildConfig.OPEN_WEATHER_API_KEY
        Log.e("API_KEY", "BuildConfig key length=${key.length} value='$key'")
        return key
    }
}