package com.davi.dev.gemmasenpai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Android 17+ blocks connections to local-network addresses (10.0.2.2, LAN back-end) without this.
        if (Build.VERSION.SDK_INT >= 37) {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
                .launch("android.permission.ACCESS_LOCAL_NETWORK")
        }
        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
