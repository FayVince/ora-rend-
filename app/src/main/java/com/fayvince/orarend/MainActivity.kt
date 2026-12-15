package com.fayvince.orarend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import com.fayvince.orarend.presentation.theme.OrarendTheme
import com.fayvince.orarend.presentation.ui.ScheduleScreen

import com.google.android.horologist.compose.layout.AppScaffold

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp()
        }
    }
}

@Composable
fun WearApp() {
    OrarendTheme {
        // Horologist AppScaffold manages global swipe-to-dismiss and time ticking globally
        AppScaffold {
            ScheduleScreen()
        }
    }
}
