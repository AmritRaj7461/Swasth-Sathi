package com.example.swasthsathi.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SyncStatusChip(unsyncedCount: Int) {
    val (backgroundColor, textColor, text) = if (unsyncedCount == 0) {
        Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Synced")
    } else {
        Triple(Color(0xFFFFF3E0), Color(0xFFEF6C00), "$unsyncedCount Unsynced")
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
