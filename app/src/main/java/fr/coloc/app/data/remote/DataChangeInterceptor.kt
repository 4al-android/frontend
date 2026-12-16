package fr.coloc.app.data.remote

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

internal class DataChangeInterceptor(private val onDataChanged: () -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.isSuccessful && request.changesData()) onDataChanged()
        return response
    }

    private fun Request.changesData(): Boolean {
        val path = url.encodedPath
        return method != "GET" && "/auth/" !in path && IGNORED_SUFFIXES.none(path::endsWith)
    }

    private companion object {
        val IGNORED_SUFFIXES = listOf("/me/devices", "/messages/typing", "/messages/read")
    }
}
