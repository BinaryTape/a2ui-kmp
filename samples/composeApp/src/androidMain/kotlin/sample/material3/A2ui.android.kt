package sample.material3

import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun catalogFunctions(): A2uiBasicCatalogV1.Functions {
    val context = LocalContext.current
    return remember(context) { A2uiBasicCatalogV1.Functions(context) }
}
