package com.michaelrmossman.onroad

import android.content.Intent
import android.os.Bundle
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.michaelrmossman.onroad.OnRoadApplication.Companion.instance
import com.michaelrmossman.onroad.ui.OnRoadApp
import com.michaelrmossman.onroad.ui.theme.OnRoadTheme
import kotlinx.coroutines.launch

class MainActivity: ComponentActivity() {

    val mainViewModel: MainViewModel by viewModels {
        MainViewModel.Factory
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* Must come before enableEdgeToEdge() */
        installSplashScreen()
        enableEdgeToEdge()
        // displayColors()

        setContent {
            OnRoadTheme {
                val layoutDirection = LocalLayoutDirection.current
                Surface(
                    modifier = Modifier
                        .padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(layoutDirection),
                            end = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateEndPadding(layoutDirection)
                        )
                ) {
                    val windowSize = calculateWindowSizeClass(
                        this@MainActivity
                    )
                    OnRoadApp(
                        layoutDirection = layoutDirection,
                        onClickLocateDbFile = {
                            lifecycleScope.launch {
                                val path = mainViewModel.getDatabasePath()
                                getFileFromExternalStorage(path)
                            }
                        },
                        onLongClickNoMap = { stringId ->
                            showNoMapMessage(stringId = stringId)
                        },
                        windowWidthSize = windowSize.widthSizeClass,
                        windowHeightSize = windowSize.heightSizeClass
                    )
                }
            }
        }
    }

    private fun showNoMapMessage(@StringRes stringId: Int) {
        val context = this.applicationContext
        Toast.makeText(context,stringId,Toast.LENGTH_LONG).show()
    }

    private fun getFileFromExternalStorage(path: String?) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            // Filter to only show openable files
            addCategory(Intent.CATEGORY_OPENABLE)
            // Filter to show only database files
            type = "application/octet-stream"
            /* Optionally, specify a URI for
               the file picker to display */
            if (path?.isNotBlank() == true) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, path)
            }
        }
        launcher.launch(intent)
    }

    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        var length: Int
        var message: String

        if (result.resultCode == RESULT_OK) {

            result.data?.data?.let { uri ->

                uri.path?.let { path ->

                    lifecycleScope.launch {
                        val context = this@MainActivity
                        val rowId = mainViewModel.upsertDatabasePath(
                            path
                        )
                        val stringId = when (rowId) {
                             1L  -> R.string.db_location_added
                            -1L  -> R.string.db_location_updated
                            else -> R.string.db_location_cancelled
                        }
                        message = getString(stringId)
                        length = when (rowId) {
                            1L,-1L -> Toast.LENGTH_SHORT
                            else -> Toast.LENGTH_LONG
                        }
                        Toast.makeText(context,message,length).show()
                    }

                }?: {
                    length = Toast.LENGTH_LONG
                    message = getString(R.string.db_location_failed)
                }

            }?: {
                length = Toast.LENGTH_LONG
                message = getString(R.string.db_location_failed)
            }

        } else {
            length = Toast.LENGTH_LONG
            message = getString(R.string.db_location_failed)
        }
    }
}