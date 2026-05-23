package com.example.tableapplication.data.remote

import com.example.tableapplication.data.preferences.SettingsStore
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerUrlInterceptor @Inject constructor(
    private val settingsStore: SettingsStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val settings = settingsStore.blockingSettings()
        val base = settings.serverUrl.trim().toHttpUrlOrNull()

        if (base == null) {
            return chain.proceed(request)
        }

        val originalPath = request.url.encodedPath.removePrefix("/")
        var basePath = base.encodedPath
        if (!basePath.endsWith("/")) {
            basePath += "/"
        }

        val newUrl = base.newBuilder()
            .encodedPath(basePath + originalPath)
            .encodedQuery(request.url.encodedQuery)
            .build()

        return chain.proceed(
            request.newBuilder()
                .url(newUrl)
                .build()
        )
    }
}
