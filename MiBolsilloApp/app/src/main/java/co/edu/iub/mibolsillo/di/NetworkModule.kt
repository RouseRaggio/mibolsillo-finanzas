package co.edu.iub.mibolsillo.di

import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 10.0.2.2 = el computador visto desde el emulador de Android
    // Emulador: "http://10.0.2.2:8000/"  ·  Celular en el mismo Wi-Fi: la IP del computador
    // Celular por USB (adb reverse tcp:8000 tcp:8000): "http://localhost:8000/"
    private const val BASE_URL = "http://10.0.2.2:8000/"

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideRetrofit(gson: Gson): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        // Extra (no visto en clase): OkHttp es el cliente HTTP que usa Retrofit por dentro.
        // Por defecto espera 10 s; Bolsi (Gemini) puede tardar más, así que se da hasta 60 s.
        .client(
            OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideMiBolsilloApi(retrofit: Retrofit): MiBolsilloApi =
        retrofit.create(MiBolsilloApi::class.java)
}
