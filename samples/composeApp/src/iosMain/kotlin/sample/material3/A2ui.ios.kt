package sample.material3

import ai.littlepress.a2ui.compat.android.content.Context
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun catalogFunctions(): A2uiBasicCatalogV1.Functions = remember { A2uiBasicCatalogV1.Functions(Context()) }
