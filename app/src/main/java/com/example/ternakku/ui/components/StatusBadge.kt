package com.example.ternakku.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.HewanStatus
import com.example.ternakku.ui.theme.StatusTerjualBgDark
import com.example.ternakku.ui.theme.StatusTerjualBgLight
import com.example.ternakku.ui.theme.StatusTerjualTextDark
import com.example.ternakku.ui.theme.StatusTerjualTextLight
import com.example.ternakku.ui.theme.StatusTersediaBgDark
import com.example.ternakku.ui.theme.StatusTersediaBgLight
import com.example.ternakku.ui.theme.StatusTersediaTextDark
import com.example.ternakku.ui.theme.StatusTersediaTextLight

/**
 * Badge pil berwarna semantik untuk menampilkan status ketersediaan ternak (`tersedia` / `terjual`).
 */
@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val isTersedia = status.equals(HewanStatus.TERSEDIA, ignoreCase = true)

    val backgroundColor = when {
        isTersedia && isDark -> StatusTersediaBgDark
        isTersedia -> StatusTersediaBgLight
        isDark -> StatusTerjualBgDark
        else -> StatusTerjualBgLight
    }

    val contentColor = when {
        isTersedia && isDark -> StatusTersediaTextDark
        isTersedia -> StatusTersediaTextLight
        isDark -> StatusTerjualTextDark
        else -> StatusTerjualTextLight
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isTersedia) Icons.Rounded.CheckCircle else Icons.Rounded.Sell,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = HewanStatus.displayLabel(status),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}
