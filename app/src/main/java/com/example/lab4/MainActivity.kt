package com.example.lab4

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {

    private lateinit var editTextUrl: EditText
    private lateinit var buttonLoad: Button
    private lateinit var webView: WebView

    // SharedPreferences file name and key for storing the last visited URL in internal storage
    private val prefsName = "WebViewPrefs"
    private val keyLastUrl = "last_url"

    private var backWarningShown = false

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextUrl = findViewById(R.id.editTextUrl)
        buttonLoad = findViewById(R.id.buttonLoad)
        webView = findViewById(R.id.webView)

        webView.settings.javaScriptEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url != null && !url.startsWith("data:")) {
                    editTextUrl.setText(url)
                    saveLastUrl(url)
                    backWarningShown = false
                }
            }
        }

        // Read last visited from internal storage
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val lastUrl = prefs.getString(keyLastUrl, null)

        if (!lastUrl.isNullOrEmpty()) {
            editTextUrl.setText(lastUrl)
            webView.loadUrl(lastUrl)
        } else {
            val welcomeHtml = """
                <html>
                <body style='display:flex; justify-content:center; align-items:center; height:100%; font-family:sans-serif; text-align:center; color:#555;'>
                    <div>
                        <p>Du kartus bakstelėkite adreso laukelį viršuje, įveskite tinklapio adresą ir spauskite „Užkrauti tinklapį“.</p>
                    </div>
                </body>
                </html>
            """.trimIndent()
            webView.loadDataWithBaseURL(null, welcomeHtml, "text/html", "UTF-8", null)
        }

        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                editTextUrl.setText("https://www.")
                editTextUrl.setSelection(editTextUrl.text.length)
                return true
            }
        })

        editTextUrl.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }

        buttonLoad.setOnClickListener {
            var url = editTextUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                    editTextUrl.setText(url)
                }
                val history = webView.copyBackForwardList()
                if (history.size == 1 && history.getItemAtIndex(0).url.startsWith("data:")) {
                    webView.clearHistory()
                }
                webView.loadUrl(url)
                saveLastUrl(url)
                backWarningShown = false
            } else {
                Toast.makeText(this, "Įveskite tinklapio adresą", Toast.LENGTH_SHORT).show()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                    backWarningShown = false
                } else {
                    if (!backWarningShown) {
                        Toast.makeText(
                            this@MainActivity,
                            "Kitą kartą paspaudus ATGAL bus uždarytas naršyklės langas",
                            Toast.LENGTH_LONG
                        ).show()
                        backWarningShown = true
                    } else {
                        finish()
                    }
                }
            }
        })
    }

    // Saves the URL asynchronously into private SharedPreferences in internal storage
    private fun saveLastUrl(url: String) {
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit {
                putString(keyLastUrl, url)
            }
    }
}