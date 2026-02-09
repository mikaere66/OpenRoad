package com.michaelrmossman.onroad

import android.app.Application
import com.michaelrmossman.onroad.data.AppContainer
import com.michaelrmossman.onroad.data.DefaultAppContainer

class OnRoadApplication: Application() {

    /* AppContainer instance, used to obtain dependencies */
    lateinit var container: AppContainer

    companion object {

        lateinit var instance: OnRoadApplication
    }

    override fun onCreate() {
        super.onCreate()
        /* Returns: /storage/emulated/0/Android/data/com.michaelrmossman.onroad/files
        android.util.Log.d("HEY","${ this.getExternalFilesDir(null)?.absolutePath }") */

        container = DefaultAppContainer(applicationContext)

        instance = this
    }
}