package com.northfield.tonpave

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.northfield.tonpave.ui.TonPaveRoot
import com.northfield.tonpave.ui.TonPaveViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TonPaveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            viewModel.handleShortcutAction(intent?.action)
        }

        val app = application as TonPaveApp
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    app.billingManager.startConnectionAndRefresh()
                }
            },
        )

        setContent {
            TonPaveRoot(
                viewModel = viewModel,
                onShareText = ::sharePlainText,
                onShareFile = ::shareUriFile,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleShortcutAction(intent.action)
    }

    private fun sharePlainText(text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(sendIntent, chooserTitle))
    }

    private fun shareUriFile(uri: Uri, mimeType: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(sendIntent, chooserTitle))
    }
}
