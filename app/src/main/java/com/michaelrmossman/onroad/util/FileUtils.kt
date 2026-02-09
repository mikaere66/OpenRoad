package com.michaelrmossman.onroad.util

import android.content.Context
import java.io.File

/**
 * File utility functions used throughout the app
 */
object FileUtils {

    fun getDataSetPdfFile(
        context: Context,
        filename: String
    ) : File {
        val appContext = context.applicationContext
        return File(appContext.filesDir,filename)
    }

    fun getInternalDbPath(
        context: Context,
        filename: String
    ): String {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath(filename)
        return dbFile.absolutePath
    }
}