package com.michaelrmossman.onroad.util

import android.graphics.Color.argb
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.michaelrmossman.onroad.R
import kotlin.random.Random

/**
 * Custom color utilities used throughout the app
 */
object ColorUtils {

    fun displayColors() { /* Call from MA.onCreate() */
        val quantity = 70

        generateRandomColors(
            quantity = quantity
        ).forEachIndexed { index, triple ->
            val red = triple.first
            val green = triple.second
            val blue = triple.third
            val rgb = "$red.0F,$green.0F,$blue.0F"
            /* After cleanup, copy and paste Log output
               into randomlyGeneratedColors() below */
            android.util.Log.d(
                "HEY",
                when (index) {
                    quantity.minus(1) -> {
                        "argb(alpha,$rgb)"
                    }
                    else -> "argb(alpha,$rgb),"
                }
            )
        }
    }

    @Suppress("SameParameterValue")
    private fun generateRandomColors(
        quantity: Int
    ) : List<Triple<Int,Int,Int>> {
        val random = Random.Default
        return List(quantity) {
            /* nextFloat does NOT have UNTIL param */
            Triple(
                random.nextInt(256), // Red
                random.nextInt(256), // Green
                random.nextInt(256)  // Blue
            )
        }
    }

    @Composable
    fun getEmptyListColor(): Color {
        return colorResource(R.color.empty_list)
    }

    /* 70 randomly generated colors, for use with 69 "RCA
       Programme Inclusion" districts, based on objectId.
       Index 0 is for any (future) ID that may exceed 69 */
    fun randomlyGeneratedColors(
        alpha: Float
    ) : List<Int> = listOf(
        argb(alpha,3.0F,184.0F,209.0F),
        argb(alpha,221.0F,205.0F,240.0F),
        argb(alpha,121.0F,86.0F,178.0F),
        argb(alpha,188.0F,61.0F,52.0F),
        argb(alpha,57.0F,189.0F,130.0F),
        argb(alpha,255.0F,110.0F,122.0F),
        argb(alpha,155.0F,180.0F,217.0F),
        argb(alpha,110.0F,18.0F,21.0F),
        argb(alpha,72.0F,77.0F,213.0F),
        argb(alpha,197.0F,155.0F,221.0F),
        argb(alpha,40.0F,139.0F,59.0F),
        argb(alpha,217.0F,60.0F,113.0F),
        argb(alpha,238.0F,158.0F,160.0F),
        argb(alpha,50.0F,112.0F,193.0F),
        argb(alpha,203.0F,255.0F,196.0F),
        argb(alpha,137.0F,127.0F,48.0F),
        argb(alpha,12.0F,11.0F,148.0F),
        argb(alpha,31.0F,77.0F,133.0F),
        argb(alpha,52.0F,36.0F,80.0F),
        argb(alpha,164.0F,194.0F,29.0F),
        argb(alpha,137.0F,129.0F,95.0F),
        argb(alpha,208.0F,114.0F,6.0F),
        argb(alpha,178.0F,155.0F,132.0F),
        argb(alpha,214.0F,189.0F,162.0F),
        argb(alpha,215.0F,76.0F,207.0F),
        argb(alpha,231.0F,18.0F,48.0F),
        argb(alpha,13.0F,213.0F,184.0F),
        argb(alpha,212.0F,218.0F,218.0F),
        argb(alpha,159.0F,1.0F,200.0F),
        argb(alpha,35.0F,178.0F,64.0F),
        argb(alpha,110.0F,144.0F,28.0F),
        argb(alpha,117.0F,85.0F,56.0F),
        argb(alpha,182.0F,212.0F,217.0F),
        argb(alpha,139.0F,200.0F,157.0F),
        argb(alpha,67.0F,156.0F,73.0F),
        argb(alpha,36.0F,240.0F,103.0F),
        argb(alpha,70.0F,228.0F,42.0F),
        argb(alpha,46.0F,141.0F,112.0F),
        argb(alpha,172.0F,197.0F,172.0F),
        argb(alpha,0.0F,159.0F,197.0F),
        argb(alpha,213.0F,221.0F,207.0F),
        argb(alpha,98.0F,244.0F,19.0F),
        argb(alpha,103.0F,81.0F,209.0F),
        argb(alpha,218.0F,3.0F,63.0F),
        argb(alpha,59.0F,177.0F,92.0F),
        argb(alpha,205.0F,170.0F,254.0F),
        argb(alpha,193.0F,149.0F,166.0F),
        argb(alpha,12.0F,136.0F,127.0F),
        argb(alpha,136.0F,48.0F,126.0F),
        argb(alpha,184.0F,153.0F,0.0F),
        argb(alpha,251.0F,158.0F,25.0F),
        argb(alpha,212.0F,229.0F,158.0F),
        argb(alpha,39.0F,121.0F,60.0F),
        argb(alpha,219.0F,132.0F,237.0F),
        argb(alpha,43.0F,255.0F,156.0F),
        argb(alpha,207.0F,54.0F,197.0F),
        argb(alpha,79.0F,154.0F,254.0F),
        argb(alpha,67.0F,222.0F,227.0F),
        argb(alpha,88.0F,89.0F,22.0F),
        argb(alpha,231.0F,37.0F,73.0F),
        argb(alpha,17.0F,246.0F,74.0F),
        argb(alpha,82.0F,12.0F,155.0F),
        argb(alpha,0.0F,105.0F,142.0F),
        argb(alpha,176.0F,172.0F,57.0F),
        argb(alpha,251.0F,176.0F,119.0F),
        argb(alpha,180.0F,116.0F,6.0F),
        argb(alpha,12.0F,156.0F,77.0F),
        argb(alpha,247.0F,156.0F,161.0F),
        argb(alpha,32.0F,143.0F,121.0F),
        argb(alpha,4.0F,243.0F,52.0F)
    )
}