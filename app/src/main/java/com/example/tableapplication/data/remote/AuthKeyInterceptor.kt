package com.example.tableapplication.data.remote

import com.example.tableapplication.data.preferences.SettingsStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthKeyInterceptor @Inject constructor(
    private val settingsStore: SettingsStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val settings = settingsStore.blockingSettings()
        val isWriteMethod = request.method in setOf("POST", "PUT", "DELETE", "PATCH")
        val headerName = if (isWriteMethod) "X-Write-Key" else "X-Read-Key"
        val key = if (isWriteMethod) settings.writeKey else settings.readKey

        val newRequest = request.newBuilder()
            .removeHeader("X-Read-Key")
            .removeHeader("X-Write-Key")
            .addHeader(headerName, key)
            .build()

        return chain.proceed(newRequest)
    }
}
