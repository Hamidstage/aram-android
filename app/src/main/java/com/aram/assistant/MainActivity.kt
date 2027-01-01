package com.aram.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AramApp()
        }
    }
}

@Composable
fun AramApp() {
    var enabled by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("آرام", fontSize = 36.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("دستیار هوشمند شخصی شما", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(32.dp))

                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("دستیار تماس", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("فعال‌سازی پاسخ‌گویی هوشمند")
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it }
                        )
                        Text(
                            if (enabled) "روشن" else "خاموش",
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("زبان دستیار: فارسی")
                Spacer(modifier = Modifier.height(12.dp))
                Text("آرام، همیشه همراه شما ❤️")
            }
        }
    }
}
