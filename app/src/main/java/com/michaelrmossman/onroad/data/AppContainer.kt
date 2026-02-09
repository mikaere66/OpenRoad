package com.michaelrmossman.onroad.data

import android.content.Context
import com.michaelrmossman.onroad.database.OnRoadDatabase
import com.michaelrmossman.onroad.model.Geometry
import com.michaelrmossman.onroad.network.OnRoadApiService
import com.michaelrmossman.onroad.util.ARC_GIS_BASE_URL
import com.michaelrmossman.onroad.util.ARC_GIS_DATA_TYPE
import com.michaelrmossman.onroad.util.DEBUG_SHOW_RETROFIT_MESSAGES
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {

    val onRoadDb: OnRoadDatabase

    val datasetRepository: DataSetRepository

    val networkRepository: NetworkRepository

    val settingRepository: SettingRepository
}

class DefaultAppContainer(context: Context): AppContainer {

    private val appModule = SerializersModule {
        polymorphic(Geometry::class) {
            subclass(Geometry.LineString::class)
            subclass(Geometry.MultiLine::class)
            subclass(Geometry.MultiPolygon::class)
            subclass(Geometry.Point::class)
            subclass(Geometry.Polygon::class)
        }
    }
    private val json = Json {
        serializersModule = appModule
        ignoreUnknownKeys = false
    }
    @Suppress("KotlinConstantConditions")
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        when (DEBUG_SHOW_RETROFIT_MESSAGES) {
            true -> setLevel(HttpLoggingInterceptor.Level.BODY)
            else -> setLevel(HttpLoggingInterceptor.Level.NONE)
        }
    }
    /* The above solution shows logcat messages similar to the previous
       Retrofit method, using setLogLevel(RestAdapter.LogLevel.FULL) */
    private val client =
       OkHttpClient.Builder().addInterceptor(loggingInterceptor).build()
    private val retrofit = Retrofit.Builder()
        .addConverterFactory(
            json.asConverterFactory(
                ARC_GIS_DATA_TYPE.toMediaType()
            )
        )
        .baseUrl(ARC_GIS_BASE_URL)
        .client(client)
        .build()
    private val retrofitService: OnRoadApiService by lazy {
        retrofit.create(OnRoadApiService::class.java)
    }

    override val onRoadDb = OnRoadDatabase.getDatabase(context)

    override val datasetRepository: DataSetRepository by lazy {
        DataSetRepository(
            onRoadDb.cityTownDao(), onRoadDb.datasetDao(),
            onRoadDb.rcaDao(), onRoadDb.regionDao(),
            onRoadDb.settingDao(), onRoadDb.speedZoneDao()
        )
    }

    override val networkRepository: NetworkRepository by lazy {
        NetworkRepository(retrofitService)
    }

    override val settingRepository: SettingRepository by lazy {
        SettingRepository(onRoadDb.settingDao())
    }
}