package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.ui.DocEditorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.DocViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: DocViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val vm: DocViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DocViewModel(applicationContext) as T
                }
            }
        }
        viewModel = vm

        // Handle incoming PDF intent from cold-start
        intent?.let { handleIncomingIntent(it, viewModel) }

        setContent {
            val settingsSharedPreferences = remember { getSharedPreferences("ai_agent_prefs", MODE_PRIVATE) }
            
            // Safely initialize the user's OpenRouter API key and make it the default provider if not set yet
            remember {
                if (settingsSharedPreferences.getString("openrouter_key", "").isNullOrBlank()) {
                    settingsSharedPreferences.edit()
                        .putString("openrouter_key", "")
                        .putString("ai_provider", "OpenRouter")
                        .apply()
                }
            }

            var appearance by remember {
                mutableStateOf(settingsSharedPreferences.getString("appearance_key", "System") ?: "System")
            }

            DisposableEffect(settingsSharedPreferences) {
                val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                    if (key == "appearance_key") {
                        appearance = settingsSharedPreferences.getString("appearance_key", "System") ?: "System"
                    }
                }
                settingsSharedPreferences.registerOnSharedPreferenceChangeListener(listener)
                onDispose {
                    settingsSharedPreferences.unregisterOnSharedPreferenceChangeListener(listener)
                }
            }

            val isDark = when (appearance) {
                "Dark Theme" -> true
                "Light Theme" -> false
                else -> isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDark, dynamicColor = false) {
                DocEditorScreen(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent, viewModel)
    }

    private fun handleIncomingIntent(intent: android.content.Intent?, viewModel: DocViewModel) {
        if (intent == null) return
        val action = intent.action
        val type = intent.type ?: ""
        val dataUri = intent.data

        val hasPdfType = try {
            type == "application/pdf" || 
            dataUri?.toString()?.lowercase()?.endsWith(".pdf") == true || 
            intent.resolveType(this)?.contains("pdf") == true
        } catch (e: Exception) {
            type == "application/pdf" || 
            dataUri?.toString()?.lowercase()?.endsWith(".pdf") == true
        }

        val isViewPdf = android.content.Intent.ACTION_VIEW == action && hasPdfType

        if (isViewPdf && dataUri != null) {
            lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val contentResolver = applicationContext.contentResolver
                    var fileName = ""
                    try {
                        contentResolver.query(dataUri, null, null, null, null)?.use { cursor ->
                            val nameId = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                            if (nameId != -1 && cursor.moveToFirst()) {
                                fileName = cursor.getString(nameId)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (fileName.isEmpty()) {
                        fileName = dataUri.lastPathSegment ?: "Imported Document"
                    }
                    if (!fileName.lowercase().endsWith(".pdf")) {
                        fileName += ".pdf"
                    }
                    val cleanedTitle = fileName.substringBeforeLast(".")

                    val pdfFile = java.io.File(
                        applicationContext.getExternalFilesDir("backend_data") ?: applicationContext.filesDir,
                        "pdf_${System.currentTimeMillis()}.pdf"
                    )
                    contentResolver.openInputStream(dataUri)?.use { inputStream ->
                        pdfFile.outputStream().use { output ->
                            inputStream.copyTo(output)
                        }
                    }

                    // Save the doc & select it
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        viewModel.createNewDocument(
                            title = cleanedTitle,
                            type = "pdf",
                            initialContent = pdfFile.absolutePath
                        )
                        android.widget.Toast.makeText(
                            applicationContext,
                            "Successfully opened PDF: $fileName",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        android.widget.Toast.makeText(
                            applicationContext,
                            "Failed to open PDF: ${e.message}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }
}
