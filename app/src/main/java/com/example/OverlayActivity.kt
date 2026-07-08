package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class OverlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as CalculatorApplication
        val appLockManager = app.appLockManager

        setContent {
            MyApplicationTheme {
                val coroutineScope = rememberCoroutineScope()
                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    PinScreen(
                        title = "Enter PIN to Unlock",
                        onPinComplete = { pin ->
                            coroutineScope.launch {
                                val valid = appLockManager.checkPin(pin)
                                if (valid) {
                                    finish()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
