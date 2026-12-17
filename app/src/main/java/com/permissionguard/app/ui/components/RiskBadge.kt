package com.permissionguard.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.ui.theme.GuardColors
import java.text.DateFormat
import java.util.Date

private data class BadgePalette(
    val background: Color,
    val border: Color,
    val content: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun RiskBadge(
    classification: RiskClassification,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = when (classification) {
        RiskClassification.NO_KNOWN_THREATS_DETECTED -> BadgePalette(
            GuardColors.GreenDeep,
            GuardColors.GreenBorder,
            GuardColors.Green,
            Icons.Outlined.VerifiedUser
        )
        RiskClassification.NEEDS_REVIEW -> BadgePalette(
            GuardColors.AmberDeep,
            GuardColors.AmberBorder,
            GuardColors.Amber,
            Icons.Outlined.WarningAmber
        )
        RiskClassification.KNOWN_THREAT -> BadgePalette(
            GuardColors.CoralDeep,
            GuardColors.CoralBorder,
            GuardColors.Coral,
            Icons.Outlined.GppBad
        )
        RiskClassification.UNKNOWN_INSUFFICIENT_DATA -> BadgePalette(
            GuardColors.SurfaceHigh,
            GuardColors.Hairline,
            GuardColors.TextSecondary,
            Icons.Outlined.HelpOutline
        )
    }

    val label = if (compact) {
        when (classification) {
            RiskClassification.NO_KNOWN_THREATS_DETECTED -> "No known threats"
            RiskClassification.NEEDS_REVIEW -> "Needs review"
            RiskClassification.KNOWN_THREAT -> "Known threat"
            RiskClassification.UNKNOWN_INSUFFICIENT_DATA -> "Unknown data"
        }
    } else {
        classification.displayLabel
    }

    Surface(
        color = palette.background,
        border = BorderStroke(1.dp, palette.border),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = palette.icon,
                contentDescription = null,
                tint = palette.content,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                color = palette.content,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Small coloured status chip used by permission rows in details and explorer views. */
@Composable
fun PermissionStateChip(label: String, state: Boolean?, modifier: Modifier = Modifier) {
    val (bg, border, fg) = when (state) {
        true -> Triple(GuardColors.GreenDeep, GuardColors.GreenBorder, GuardColors.Green)
        false -> Triple(GuardColors.SurfaceHigh, GuardColors.Hairline, GuardColors.TextSecondary)
        null -> Triple(GuardColors.AzureDeep, Color(0xFF1F4F82), GuardColors.AzureSoft)
    }
    Surface(
        color = bg,
        border = BorderStroke(1.dp, border),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

fun formatTimestamp(epochMs: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMs))
}

/** Friendly "Today, 2:45 PM" style label for scan summaries. */
fun formatFriendlyTimestamp(epochMs: Long): String {
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = epochMs }
    val sameDay = now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) &&
        now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)
    val time = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(epochMs))
    return if (sameDay) "Today, $time" else DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMs))
}
