package com.example.smartparking.presentation.guard.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.smartparking.core.ui.theme.SlotEmptyBg
import com.example.smartparking.core.ui.theme.SlotEmptyColor
import com.example.smartparking.core.ui.theme.SlotGuidingBg
import com.example.smartparking.core.ui.theme.SlotGuidingColor
import com.example.smartparking.core.ui.theme.SlotOccupiedBg
import com.example.smartparking.core.ui.theme.SlotOccupiedColor
import com.example.smartparking.core.ui.theme.SlotWrongParkingBg
import com.example.smartparking.core.ui.theme.SlotWrongParkingColor
import com.example.smartparking.domain.model.ParkingSlot
import com.example.smartparking.domain.model.SlotStatus

@Composable
fun ParkingSlotStatusBar(
    slots: List<ParkingSlot>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val wrongSlots = slots.filter { it.status == SlotStatus.WRONG_PARKING }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Giám sát 5 ô đỗ (A1 – E1)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val emptyCount = slots.count { it.status == SlotStatus.EMPTY }
                Text(
                    text = "Trống: $emptyCount/${slots.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slots.forEach { slot ->
                    ParkingSlotTile(
                        slot = slot,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (wrongSlots.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = SlotWrongParkingBg,
                    border = BorderStroke(1.dp, SlotWrongParkingColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = SlotWrongParkingColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Cảnh báo đỗ sai tại ô: ${wrongSlots.joinToString(", ") { it.slotId }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlotWrongParkingColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            SlotStatusLegend()
        }
    }
}

@Composable
private fun ParkingSlotTile(
    slot: ParkingSlot,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wrong_slot_pulse")
    val pulsingColor by infiniteTransition.animateColor(
        initialValue = SlotWrongParkingBg,
        targetValue = SlotWrongParkingColor.copy(alpha = 0.28f),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wrong_slot_bg"
    )

    val (bgColor, accentColor, label) = when (slot.status) {
        SlotStatus.EMPTY -> Triple(SlotEmptyBg, SlotEmptyColor, "Trống")
        SlotStatus.GUIDING -> Triple(SlotGuidingBg, SlotGuidingColor, "Đang dẫn")
        SlotStatus.OCCUPIED -> Triple(SlotOccupiedBg, SlotOccupiedColor, "Có xe")
        SlotStatus.WRONG_PARKING -> Triple(pulsingColor, SlotWrongParkingColor, "Đỗ sai")
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (slot.status == SlotStatus.WRONG_PARKING) 1.5.dp else 1.dp,
            color = accentColor.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = slot.slotId,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            val uidText = slot.currentUid?.let { "#$it" } ?: "—"
            Text(
                text = uidText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SlotStatusLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LegendDot(color = SlotEmptyColor, label = "Trống")
        LegendDot(color = SlotGuidingColor, label = "Đang dẫn")
        LegendDot(color = SlotOccupiedColor, label = "Có xe")
        LegendDot(color = SlotWrongParkingColor, label = "Đỗ sai")
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
