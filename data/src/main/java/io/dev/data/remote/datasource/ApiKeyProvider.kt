package io.dev.data.remote.datasource

interface ApiKeyProvider {
    fun get(): String
}