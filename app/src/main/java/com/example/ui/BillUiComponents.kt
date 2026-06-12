package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Color Palette
val SlateDark = Color(0xFFFBF9F1)
val CharcoalDark = Color(0xFFFFFFFF)
val BorderColor = Color(0xFFE2E4D5)
val AccentTeal = Color(0xFF4A6741)
val AccentTealLight = Color(0xFF43493E)
val OrangeFlame = Color(0xFFB45309)
val SoftGreen = Color(0xFF15803D)
val SoftRed = Color(0xFFB91C1C)
val SoftGray = Color(0xFF74796D)
val SoftCream = Color(0xFF1C1C17)
val StatsContainerTone = Color(0xFFF3F4E9)

object CategoryHelper {
    fun getIcon(category: String): ImageVector {
        return when (category.lowercase()) {
            "utilities" -> Icons.Default.FlashOn
            "subscription" -> Icons.Default.PlayCircle
            "rent & housing" -> Icons.Default.Home
            "credit card & loans" -> Icons.Default.Payment
            "insurance & health" -> Icons.Default.LocalHospital
            else -> Icons.Default.ReceiptLong
        }
    }

    fun getColor(category: String): Color {
        return when (category.lowercase()) {
            "utilities" -> Color(0xFFEAB308) // Amber
            "subscription" -> Color(0xFF3B82F6) // Blue
            "rent & housing" -> Color(0xFF8B5CF6) // Purple
            "credit card & loans" -> Color(0xFF10B981) // Emerald
            "insurance & health" -> Color(0xFFEC4899) // Pink
            else -> Color(0xFF64748B) // Slate
        }
    }

    val list = listOf(
        "Utilities",
        "Subscription",
        "Rent & Housing",
        "Credit Card & Loans",
        "Insurance & Health",
        "Other"
    )
}

@Composable
fun SectionHeader(title: String, icon: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AccentTealLight,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "paid" -> SoftGreen.copy(alpha = 0.15f) to SoftGreen
        "unpaid" -> OrangeFlame.copy(alpha = 0.15f) to OrangeFlame
        "overdue" -> SoftRed.copy(alpha = 0.15f) to SoftRed
        "cancelled" -> SoftGray.copy(alpha = 0.15f) to SoftGray
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(0.5.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = StatsContainerTone
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = SoftGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = SoftCream
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun GatewayOptionCard(
    name: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) AccentTeal else BorderColor
    val bgColor = if (isSelected) AccentTeal.copy(alpha = 0.08f) else CharcoalDark

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = AccentTeal,
                unselectedColor = SoftGray
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) AccentTeal else SoftGray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SoftCream
        )
    }
}
