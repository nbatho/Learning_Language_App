package com.example.languagelearning.core.network

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// One Retrofit instance per base URL; every *Api interface is created from it.
fun createRetrofit(baseUrl: String, readTimeoutSeconds: Long = 20): Retrofit = Retrofit.Builder()
    .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
    .client(OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
        // Release idle sockets before the local backend's HTTP keep-alive timeout.
        .connectionPool(ConnectionPool(5, 4, TimeUnit.SECONDS))
        // A silent retry could replay a consumed refresh token.
        .retryOnConnectionFailure(false).build())
    .addConverterFactory(GsonConverterFactory.create(
        GsonBuilder().registerTypeAdapterFactory(PageTypeAdapterFactory()).create(),
    ))
    .build()

/** nextCursor must exist even when null; omitted is a broken page, not its last page. */
private class PageTypeAdapterFactory : TypeAdapterFactory {
    override fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
        if (type.rawType != Page::class.java) return null
        val delegate = gson.getDelegateAdapter(this, type)
        return object : TypeAdapter<T>() {
            override fun read(reader: JsonReader): T {
                val tree = JsonParser.parseReader(reader)
                if (!tree.isJsonObject || !tree.asJsonObject.has("nextCursor") ||
                    tree.asJsonObject.get("items")?.isJsonArray != true) {
                    throw JsonParseException("Page must contain items and nextCursor")
                }
                return delegate.fromJsonTree(tree)
            }

            override fun write(writer: JsonWriter, value: T) = delegate.write(writer, value)
        }
    }
}

/**
 * Plain client for signed storage URLs (media upload PUT). It never carries the API's Bearer token:
 * requests are built by hand and nothing adds an Authorization header. Writes may take a while on
 * slow networks, hence the longer write timeout.
 */
fun createUploadClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
    .retryOnConnectionFailure(false)
    .build()
