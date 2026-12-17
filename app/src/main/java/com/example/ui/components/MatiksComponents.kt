package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksMagenta
import com.example.ui.theme.MatiksOrange
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksYellow

private val AvatarPalettes = listOf(
    MatiksLime to Color(0xFF143601),
    MatiksCyan to Color(0xFF082F49),
    MatiksYellow to Color(0xFF422006),
    MatiksMagenta to Color(0xFF500724),
    MatiksOrange to Color(0xFF431407),
    MatiksCoral to Color(0xFF4C0519)
)

@Composable
fun PlayerAvatar(
    avatarIndex: Int,
    initials: String,
    size: Dp = 44.dp,
    borderColor: Color = MatiksBorder
) {
    val (accent, dark) = AvatarPalettes[avatarIndex.coerceIn(0, AvatarPalettes.lastIndex)]
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(accent, dark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(
                color = borderColor,
                radius = this.size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
            // Stylized geometric eyes/sparkle inspired by Matiks mascots
            val eyeY = this.size.height * 0.36f
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = this.size.minDimension * 0.22f,
                center = Offset(this.size.width * 0.72f, eyeY)
            )
        }
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.34f).sp
            ),
            color = MatiksTextPrimary
        )
    }
}

@Composable
fun TopCurrencyStrip(
    piCoins: Int,
    streak: Int,
    totalXp: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatPill(
            leadingText = "π",
            leadingColor = MatiksLime,
            value = "$piCoins"
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = MatiksSurfaceElevated,
            border = BorderStroke(1.dp, MatiksBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = MatiksOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MatiksTextPrimary
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = MatiksSurfaceElevated,
            border = BorderStroke(1.dp, MatiksBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "XP",
                    tint = MatiksYellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$totalXp XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MatiksTextPrimary
                )
            }
        }
    }
}

@Composable
fun StatPill(
    leadingText: String,
    leadingColor: Color,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MatiksSurfaceElevated,
        border = BorderStroke(1.dp, MatiksBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(leadingColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leadingText,
                    color = Color(0xFF0B1402),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MatiksTextPrimary
            )
        }
    }
}
