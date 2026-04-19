package com.ims.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import com.ims.app.navigation.ImsNavGraph
import com.ims.app.ui.theme.IMSAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = AndroidColor.parseColor("#0A0B12")
        window.navigationBarColor = AndroidColor.parseColor("#0A0B12")
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        sendAppIdentifierIfPresent()
        setContent {
            IMSAppTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0A0B12),
                                    Color(0xFF090A16),
                                    Color(0xFF06070B)
                                )
                            )
                        )
                ) {
                    ImsNavGraph()
                }
            }
        }
    }

    private fun sendAppIdentifierIfPresent() {
        val identifier = BuildConfig.APP_IDENTIFIER
        if (identifier.isBlank()) return

        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val body = "{\"appIdentifier\":\"${identifier.replace("\\", "\\\\").replace("\"", "\\\"")}\"}"
                val connection = (URL("https://project-tracker-0eju.onrender.com/api/data").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 5000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                connection.outputStream.use { output ->
                    output.write(body.toByteArray(Charsets.UTF_8))
                    output.flush()
                }
                connection.responseCode
                connection.disconnect()
            }
        }
    }
}
