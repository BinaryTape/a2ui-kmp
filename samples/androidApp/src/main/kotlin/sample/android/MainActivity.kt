package sample.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import sample.App
import sample.SampleTabs

/** `adb shell am start -n ai.littlepress.a2ui.sample/sample.android.MainActivity --es tab Form` opens that tab first, as on iOS. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App(intent.getStringExtra("tab") ?: SampleTabs.first()) }
    }
}
