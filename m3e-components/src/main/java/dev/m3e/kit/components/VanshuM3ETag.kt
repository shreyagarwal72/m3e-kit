// SPDX-License-Identifier: GPL-3.0-or-later
// From Spectra's Debloater screen.
package dev.m3e.kit.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.m3e.kit.core.VanshuM3EText

@Composable
fun VanshuM3ETag(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    content: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = background, contentColor = content) {
        Text(text, style = VanshuM3EText.badge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}
