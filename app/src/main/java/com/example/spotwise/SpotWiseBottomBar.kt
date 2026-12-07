package com.example.spotwise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.content.Intent

enum class SpotWiseTab {
    PROFILE, FAVORITES, HOME
}

private val NavGreen = Color(0xFF1E6B3A)
private val NavGray = Color(0xFF7A7A7A)

private val NavFont = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

private fun navIcon(path: String, outline: Boolean = false): ImageVector {
    val nodes = PathParser().parsePathString(path).toNodes()

    val builder = ImageVector.Builder(
        "NavIcon", 24.dp, 24.dp, 24f, 24f
    )

    if (outline) {
        builder.addPath(
            nodes,
            pathFillType = PathFillType.NonZero,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    } else {
        builder.addPath(
            nodes,
            fill = SolidColor(Color.Black)
        )
    }

    return builder.build()
}

private val NavProfileIcon = navIcon(
    "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
)

private val NavFavoritesIcon = navIcon(
    "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z",
    outline = true
)

private val NavHomeIcon = navIcon(
    "M4 11.5l8-7 8 7V20H4z M10 20v-5h4v5",
    outline = true
)

@Composable
fun SpotWiseBottomBar(
    selectedTab: SpotWiseTab,
    onTabSelected: (SpotWiseTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = NavProfileIcon,
                label = "Profile",
                selected = selectedTab == SpotWiseTab.PROFILE
            ) {
                onTabSelected(SpotWiseTab.PROFILE)
            }

            NavItem(
                icon = NavFavoritesIcon,
                label = "Favorites",
                selected = selectedTab == SpotWiseTab.FAVORITES
            ) {
                onTabSelected(SpotWiseTab.FAVORITES)
            }

            NavItem(
                icon = NavHomeIcon,
                label = "Home",
                selected = selectedTab == SpotWiseTab.HOME
            ) {
                onTabSelected(SpotWiseTab.HOME)
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) NavGreen else NavGray

    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(26.dp)
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = label,
            fontFamily = NavFont,
            fontSize = 13.sp,
            color = color,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            }
        )

        Spacer(Modifier.height(4.dp))

        Box(
            Modifier
                .width(80.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(
                    if (selected) NavGreen else Color.Transparent
                )
        )
    }
}
fun openTab(context: Context, current: SpotWiseTab, target: SpotWiseTab) {
    if (current == target) return

    val destination = when (target) {
        SpotWiseTab.PROFILE -> ProfileActivity::class.java
        SpotWiseTab.FAVORITES -> FavoritesActivity::class.java
        SpotWiseTab.HOME -> MainActivity::class.java
    }

    val intent = Intent(context, destination)
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    context.startActivity(intent)
}