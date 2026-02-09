package com.michaelrmossman.onroad.data

import android.content.Context
import android.util.Log
import com.michaelrmossman.onroad.model.FeatureCollection
import com.michaelrmossman.onroad.network.OnRoadApiService
import com.michaelrmossman.onroad.network.UrlResponse
import com.michaelrmossman.onroad.util.DEBUG_SHOW_ADDITIONAL_MESSAGES
import com.michaelrmossman.onroad.util.FeatureCollectionDataSerializer
import com.michaelrmossman.onroad.util.errorMessage
import com.michaelrmossman.onroad.util.filename
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class NetworkRepository(
    private val apiService: OnRoadApiService
) {

    companion object { const val TAG = "NetworkRepository" }

    fun getFeatureCollection(
        callback: (UrlResponse) -> Unit,
        context: Context,
        dataUrl: String,
        dbFilename: String?
    ) {

        val call = apiService.getFeatureCollection(
            dataUrl = dataUrl
        )
        call.enqueue(object: Callback<FeatureCollection> {
            override fun onResponse(
                call:     Call<FeatureCollection>,
                response: Response<FeatureCollection>
            ) {
                if (response.errorBody() != null) {
                    callback(
                        UrlResponse(
                            responseCode = response.code(),
                            responseMessage =
                                response.errorBody()?.errorMessage()
                        )
                    )

                } else if (response.isSuccessful) {

                    response.body()?.let { responseBody ->

                        /* e.g. attachment; filename="Road_Area_Events.geojson" */
                        if (DEBUG_SHOW_ADDITIONAL_MESSAGES) {
                            val headers = response.headers()
                            headers["Content-Disposition"]?.let { content ->
                                Log.d(TAG,"Content disposition: ".plus(
                                    "'$content'"
                                ))
                            }
                        }

                        val outputFilename = when (dbFilename) {
                            /* Filename could be null, e.g. EvCharging
                               in which case, it's already in database */
                            null -> response.headers().filename()
                            else -> dbFilename
                        }

                        var success = false
                        outputFilename?.let { filename ->
                            val serializer =
                                FeatureCollectionDataSerializer(context)
                            success =
                                serializer.serializeFeatureCollectionToFile(
                                    collection = responseBody,
                                    filename = filename
                                )
                        }

                        callback(
                            UrlResponse(
                                collection = responseBody,
                                filename = when (success) {
                                    true -> outputFilename
                                    else -> null
                                },
                                responseCode = response.code()
                            )
                        )
                    }

                } else {
                    callback(
                        UrlResponse(
                            responseCode = response.code()
                        )
                    )
                }
            }

            override fun onFailure(
                call: Call<FeatureCollection>, throwable: Throwable
            ) {
                callback(
                    UrlResponse(
                        responseCode = 0
                    )
                )
                println(throwable)
            }
        })
    }
}