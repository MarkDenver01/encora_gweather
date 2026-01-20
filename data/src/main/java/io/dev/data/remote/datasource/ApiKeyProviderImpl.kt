package io.dev.data.remote.datasource

import io.dev.domain.qualifier.OpenWeatherApiKey
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class ApiKeyProviderImpl @Inject constructor(
    @param:OpenWeatherApiKey private val apiKey: String
) : ApiKeyProvider {

    override fun get(): String = apiKey
}