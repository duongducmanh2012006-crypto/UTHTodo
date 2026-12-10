package com.uth.todo.data

import com.uth.todo.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface TaskApi {
    @GET("mock/teach/tasks")
    suspend fun getTasks(): List<TaskDto>

    @POST("mock/teach/tasks")
    suspend fun createTask(
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ResponseBody>

    @GET("mock/teach/tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): TaskDto

    @PATCH("mock/teach/tasks/{id}")
    suspend fun patchTask(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ResponseBody>

    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): Response<ResponseBody>
}

object ApiClient {
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer ${BuildConfig.API_TOKEN}")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val taskApi: TaskApi = Retrofit.Builder()
        .baseUrl("https://share.tryapps.store/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TaskApi::class.java)
}