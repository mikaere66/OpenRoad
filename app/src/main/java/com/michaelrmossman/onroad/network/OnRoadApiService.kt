package com.michaelrmossman.onroad.network

import com.michaelrmossman.onroad.model.FeatureCollection
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Url

interface OnRoadApiService {

    @GET
    fun getPdfFileUserManual(
        @Url pdfUrl: String
    ) : Call<ResponseBody>

    @GET
    fun getFeatureCollection(
        @Url dataUrl: String
    ) : Call<FeatureCollection>
}