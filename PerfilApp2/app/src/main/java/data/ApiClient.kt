package data

import com.elder.perfilapp.data.ApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

    private fun getTokenFromStorage(): String? {
        return null
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val token = getTokenFromStorage()

        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        chain.proceed(newRequest)
    }

    private val ok = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl("http://192.168.1.79:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(ok)
        .build()
        .create(ApiService::class.java)
}