package com.example.ui.duel

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BeamMass
import com.example.game.GravityBalancePuzzle
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextMuted
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun GravityBalanceStage(
    state: DuelUiState,
    onSelectTrayMass: (Int) -> Unit,
    onBeamSlotTap: (Int) -> Unit,
    onResetBeam: () -> Unit
) {
    val netTorque = GravityBalancePuzzle.computeNetTorque(state.gravityPlacedMasses)
    val hasMovablePlaced = state.gravityPlacedMasses.any { !it.fixedAnchor }
    val isBalanced = netTorque == 0 && hasMovablePlaced

    val targetAngle = (netTorque * 0.9f).coerceIn(-18f, 18f)
    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "beamAngle"
    )

    val torqueBreakdown = state.gravityPlacedMasses
        .sortedBy { it.position ?: 0 }
        .joinToString(" + ") { "(${it.massKg}×${it.position ?: 0})" }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 940.dp)
    ) {
        val isWide = maxWidth >= 620.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    TorqueTelemetryBanner(
                        netTorque = netTorque,
                        isBalanced = isBalanced,
                        breakdown = torqueBreakdown
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PhysicsLeverCanvas(
                        placedMasses = state.gravityPlacedMasses,
                        animatedAngle = animatedAngle,
                        isBalanced = isBalanced,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 440.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BeamSlotSelectorRow(
                        placedMasses = state.gravityPlacedMasses,
                        onBeamSlotTap = onBeamSlotTap
                    )
                    MassTraySelector(
                        trayMasses = state.gravityTrayMasses,
                        selectedTrayId = state.gravitySelectedTrayId,
                        hasMovablePlaced = hasMovablePlaced,
                        onSelectTrayMass = onSelectTrayMass,
                        onResetBeam = onResetBeam
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                TorqueTelemetryBanner(
                    netTorque = netTorque,
                    isBalanced = isBalanced,
                    breakdown = torqueBreakdown
                )
                PhysicsLeverCanvas(
                    placedMasses = state.gravityPlacedMasses,
                    animatedAngle = animatedAngle,
                    isBalanced = isBalanced,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
                BeamSlotSelectorRow(
                    placedMasses = state.gravityPlacedMasses,
                    onBeamSlotTap = onBeamSlotTap
                )
                MassTraySelector(
                    trayMasses = state.gravityTrayMasses,
                    selectedTrayId = state.gravitySelectedTrayId,
                    hasMovablePlaced = hasMovablePlaced,
                    onSelectTrayMass = onSelectTrayMass,
                    onResetBeam = onResetBeam
                )
            }
        }
    }
}

@Composable
private fun TorqueTelemetryBanner(
    netTorque: Int,
    isBalanced: Boolean,
    breakdown: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isBalanced) MatiksEmerald.copy(alpha = 0.18f) else MatiksSurfaceElevated,
        border = BorderStroke(1.dp, if (isBalanced) MatiksEmerald else MatiksBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Balance,
                    contentDescription = "Torque Balance",
                    tint = if (isBalanced) MatiksEmerald else MatiksYellow,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isBalanced) {
                        "EQUILIBRIUM ACHIEVED!"
                    } else {
                        "NET TORQUE: ${if (netTorque > 0) "+$netTorque" else "$netTorque"} N·m"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isBalanced) MatiksEmerald else MatiksYellow
                )
            }
            if (breakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Σ(m × r) = $breakdown",
                    style = MaterialTheme.typography.labelSmall,
                    color = MatiksTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PhysicsLeverCanvas(
    placedMasses: List<BeamMass>,
    animatedAngle: Float,
    isBalanced: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val blockTextStyle = TextStyle(
        color = MatiksOnLime,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
    val tickTextStyle = TextStyle(
        color = MatiksTextSecondary,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val pivotY = size.height * 0.68f

            // Reference horizontal equilibrium horizon line
            drawLine(
                color = MatiksBorder.copy(alpha = 0.55f),
                start = Offset(size.width * 0.06f, pivotY),
                end = Offset(size.width * 0.94f, pivotY),
                strokeWidth = 1.dp.toPx()
            )

            // Fulcrum triangle
            val triangle = Path().apply {
                moveTo(cx, pivotY)
                lineTo(cx - 24.dp.toPx(), pivotY + 42.dp.toPx())
                lineTo(cx + 24.dp.toPx(), pivotY + 42.dp.toPx())
                close()
            }
            drawPath(triangle, color = MatiksBorder)

            val beamWidth = size.width * 0.90f
            val beamHeight = 10.dp.toPx()

            rotate(degrees = animatedAngle, pivot = Offset(cx, pivotY)) {
                // Main Beam
                drawRoundRect(
                    color = if (isBalanced) MatiksEmerald else MatiksLime,
                    topLeft = Offset(cx - beamWidth / 2f, pivotY - beamHeight / 2f),
                    size = Size(beamWidth, beamHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // Tick marks, position labels, and placed mass blocks (-4..+4)
                for (pos in -4..4) {
                    if (pos == 0) continue
                    val x = cx + (pos / 4.5f) * (beamWidth / 2f)
                    drawLine(
                        color = MatiksTextMuted,
                        start = Offset(x, pivotY - 10.dp.toPx()),
                        end = Offset(x, pivotY + 10.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )

                    val tickLabel = if (pos > 0) "+$pos" else "$pos"
                    val tickLayout = textMeasurer.measure(tickLabel, tickTextStyle)
                    drawText(
                        textLayoutResult = tickLayout,
                        topLeft = Offset(
                            x - tickLayout.size.width / 2f,
                            pivotY + 12.dp.toPx()
                        )
                    )

                    val massBlock = placedMasses.firstOrNull { it.position == pos }
                    if (massBlock != null) {
                        val boxSize = (30 + massBlock.massKg * 3).dp.toPx()
                        val blockColor = when {
                            isBalanced -> MatiksEmerald
                            massBlock.fixedAnchor -> MatiksYellow
                            else -> MatiksCyan
                        }
                        val blockTop = pivotY - beamHeight / 2f - boxSize - 2.dp.toPx()
                        drawRoundRect(
                            color = blockColor,
                            topLeft = Offset(x - boxSize / 2f, blockTop),
                            size = Size(boxSize, boxSize),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )

                        val weightLabel = "${massBlock.massKg}kg"
                        val weightLayout = textMeasurer.measure(weightLabel, blockTextStyle)
                        drawText(
                            textLayoutResult = weightLayout,
                            topLeft = Offset(
                                x - weightLayout.size.width / 2f,
                                blockTop + (boxSize - weightLayout.size.height) / 2f
                            )
                        )
                    }
                }
            }

            // Pivot center equilibrium indicator dot
            drawCircle(
                color = if (isBalanced) MatiksEmerald else MatiksCoral,
                radius = 5.dp.toPx(),
                center = Offset(cx, pivotY)
            )
        }
    }
}

@Composable
private fun BeamSlotSelectorRow(
    placedMasses: List<BeamMass>,
    onBeamSlotTap: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TAP A BEAM POSITION TO PLACE OR REMOVE MASS",
            style = MaterialTheme.typography.labelSmall,
            color = MatiksTextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(-4, -3, -2, -1, 1, 2, 3, 4).forEach { pos ->
                val block = placedMasses.firstOrNull { it.position == pos }
                val bg = when {
                    block?.fixedAnchor == true -> MatiksYellow.copy(alpha = 0.2f)
                    block != null -> MatiksCyan.copy(alpha = 0.24f)
                    else -> MatiksSurfaceElevated
                }
                val border = when {
                    block?.fixedAnchor == true -> MatiksYellow
                    block != null -> MatiksCyan
                    else -> MatiksBorder
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBeamSlotTap(pos)
                        }
                        .testTag("beam_slot_$pos"),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (pos > 0) "+$pos" else "$pos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MatiksTextSecondary
                        )
                        Text(
                            text = block?.let { "${it.massKg}kg" } ?: "·",
                            style = MaterialTheme.typography.labelMedium,
                            color = MatiksTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MassTraySelector(
    trayMasses: List<BeamMass>,
    selectedTrayId: Int?,
    hasMovablePlaced: Boolean,
    onSelectTrayMass: (Int) -> Unit,
    onResetBeam: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MASS TRAY (SELECT BLOCK)",
            style = MaterialTheme.typography.labelSmall,
            color = MatiksTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            trayMasses.forEach { mass ->
                val isSelected = selectedTrayId == mass.id
                Surface(
                    modifier = Modifier
                        .size(width = 76.dp, height = 54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTrayMass(mass.id) }
                        .testTag("tray_mass_${mass.massKg}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MatiksCyan else MatiksSurface,
                    border = BorderStroke(2.dp, if (isSelected) MatiksLime else MatiksBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${mass.massKg} kg",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) MatiksOnLime else MatiksTextPrimary
                        )
                    }
                }
            }
        }

        if (hasMovablePlaced) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onResetBeam,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reset_beam_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MatiksBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MatiksTextSecondary)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RESET BEAM", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
