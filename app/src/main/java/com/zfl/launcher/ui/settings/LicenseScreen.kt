package com.zfl.launcher.ui.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zfl.launcher.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val HEADING_MAX_LENGTH = 60

/** GPL-3.0 and the Cames brand license, both bundled in the APK so they work offline. */
@Composable
fun LicenseScreen(onBack: () -> Unit) {
    val resources = LocalResources.current
    var shown by rememberSaveable { mutableStateOf(R.raw.gpl_3_0) }
    val paragraphs: List<String> by produceState(emptyList(), shown) {
        value = withContext(Dispatchers.IO) {
            val text = resources.openRawResource(shown).bufferedReader().use { it.readText() }
            // The GPL wraps lines inside a paragraph; the Cames text keeps one item per line.
            if (shown == R.raw.gpl_3_0) {
                text.split(Regex("\n\\s*\n")).map { p -> p.lines().joinToString(" ") { it.trim() } }
            } else {
                text.lines()
            }.filter { it.isNotBlank() }
        }
    }

    SettingsPage(title = stringResource(R.string.row_license), onBack = onBack) {
        item {
            SettingsCard {
                Text(
                    stringResource(R.string.license_summary),
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(16.dp),
                )
                NavRow(Icons.Rounded.Gavel, stringResource(R.string.license_show_gpl), onClick = { shown = R.raw.gpl_3_0 })
                NavRow(Icons.Rounded.Public, stringResource(R.string.license_show_cames), onClick = { shown = R.raw.cames_license })
            }
            Spacer(Modifier.height(20.dp))
        }
        items(paragraphs) { paragraph ->
            // Short lines are headings ("Preamble", "0. Definitions.", ...).
            val isHeading = paragraph.length < HEADING_MAX_LENGTH
            Text(
                paragraph,
                color = if (isHeading) Color.White else Color.White.copy(alpha = 0.75f),
                fontSize = if (isHeading) 15.sp else 13.sp,
                fontWeight = if (isHeading) FontWeight.SemiBold else FontWeight.Normal,
                lineHeight = 19.sp,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = if (isHeading) 14.dp else 6.dp, bottom = 6.dp),
            )
        }
    }
}
