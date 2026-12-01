package com.coletasolidaria.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.ui.theme.colors
import com.coletasolidaria.app.util.DateFormatter

@Composable
fun StatusChip(status: PickupStatus, modifier: Modifier = Modifier) {
    val colors = status.colors()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.container)
            .padding(start = 8.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(colors.content)
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.content
        )
    }
}

@Composable
fun AddressLine(address: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = address,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Selo cinza arredondado (ex.: bairro da coleta). */
@Composable
fun TagBadge(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.widthIn(max = 120.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = CircleShape
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Card de coleta na visão do morador. */
@Composable
fun ResidentPickupCard(
    pickup: Pickup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier, onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.Recycling,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pickup.materialsLabel,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = DateFormatter.dateWithSlot(pickup.date, pickup.timeSlot),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(status = pickup.status)
        }
        AddressLine(address = pickup.fullAddress)
    }
}

/** Card de solicitação pendente na visão do catador. */
@Composable
fun CollectorRequestCard(
    pickup: Pickup,
    onDetailsClick: () -> Unit,
    onAcceptClick: () -> Unit,
    isAccepting: Boolean,
    modifier: Modifier = Modifier,
    acceptEnabled: Boolean = true
) {
    AppCard(modifier = modifier, onClick = onDetailsClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.Inventory2,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pickup.materialsLabel,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = DateFormatter.dateWithSlot(pickup.date, pickup.timeSlot),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (pickup.neighborhood.isNotBlank()) {
                TagBadge(text = pickup.neighborhood)
            }
        }
        AddressLine(address = pickup.address)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDetailsClick) {
                Text("Ver detalhes")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAcceptClick,
                enabled = acceptEnabled && !isAccepting
            ) {
                if (isAccepting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Aceitar coleta")
                }
            }
        }
    }
}

/** Mapa ilustrativo (o protótipo não usa geolocalização real). */
@Composable
fun MapPlaceholder(modifier: Modifier = Modifier, height: Dp = 150.dp) {
    val streetColor = Color.White.copy(alpha = 0.7f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(streetColor, topLeft = Offset(0f, h * 0.27f), size = Size(w, 10.dp.toPx()))
            drawRect(streetColor, topLeft = Offset(0f, h * 0.70f), size = Size(w, 8.dp.toPx()))
            drawRect(streetColor, topLeft = Offset(w * 0.27f, 0f), size = Size(8.dp.toPx(), h))
            drawRect(streetColor, topLeft = Offset(w * 0.70f, 0f), size = Size(10.dp.toPx(), h))
        }
        IconCircle(
            icon = Icons.Filled.LocationOn,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            size = 36.dp,
            iconSize = 20.dp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
