package com.ims.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.ims.app.navigation.ImsNavGraph
import com.ims.app.ui.theme.IMSAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sendAppIdentifierIfPresent()
        setContent {
            IMSAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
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
