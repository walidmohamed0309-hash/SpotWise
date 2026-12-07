package com.example.spotwise

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.spotwise.ui.theme.SpotwiseTheme

private val PrGreen = Color(0xFF1E6B3A)
private val PrMint = Color(0xFFE3F2E4)
private val PrText = Color(0xFF1F1F1F)
private val PrGray = Color(0xFF7A7A7A)
private val PrBg = Color(0xFFFCFDFC)
private val PrFont = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

private fun prIcon(d: String, outline: Boolean = false, evenOdd: Boolean = false): ImageVector {
    val nodes = PathParser().parsePathString(d).toNodes()
    val b = ImageVector.Builder("icon", 24.dp, 24.dp, 24f, 24f)
    if (outline) {
        b.addPath(
            nodes,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    } else {
        b.addPath(
            nodes,
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black)
        )
    }
    return b.build()
}

private const val HEART = "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"

private val PrPerson = prIcon("M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z")
private val PrHeart = prIcon(HEART)
private val PrHeartLine = prIcon(HEART, outline = true)
private val PrPin = prIcon("M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z", evenOdd = true)
private val PrStar = prIcon("M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z")
private val PrGear = prIcon("M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z", evenOdd = true)
private val PrEdit = prIcon("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z")
private val PrLogout = prIcon("M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z")
private val PrChevron = prIcon("M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z")
private val PrHome = prIcon("M4 11.5l8-7 8 7V20H4z M10 20v-5h4v5", outline = true)

class ProfileActivity : ComponentActivity() {

    private var favCount by mutableStateOf(0)
    private var userName by mutableStateOf("Guest User")

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = PrGreen.toArgb()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        userName = getSharedPreferences("spotwise_profile", MODE_PRIVATE)
            .getString("name", "Guest User") ?: "Guest User"

        setContent {
            SpotwiseTheme {
                ProfileScreen(
                    name = userName,
                    favorites = favCount,
                    onSaveName = { newName ->
                        userName = newName
                        getSharedPreferences("spotwise_profile", MODE_PRIVATE)
                            .edit().putString("name", newName).apply()
                    },
                    onFavorites = { startActivity(Intent(this, FavoritesActivity::class.java)) },
                    onHome = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    onLogout = {
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        favCount = FavoritesStore.getIds(this).size
    }
}

@Composable
private fun ProfileScreen(
    name: String,
    favorites: Int,
    onSaveName: (String) -> Unit,
    onFavorites: () -> Unit,
    onHome: () -> Unit,
    onLogout: () -> Unit
) {
    var dialog by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf(name) }

    Column(Modifier.fillMaxSize().background(PrBg)) {

        Box(Modifier.fillMaxWidth().height(190.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E6B3A), Color(0xFF34894F)),
                        Offset(0f, 0f),
                        Offset(w, h)
                    )
                )
                val ghost = Color(0xFF0F4A26).copy(alpha = 0.35f)
                drawRect(ghost, Offset(w * 0.56f, h * 0.10f), Size(w * 0.04f, h * 0.9f))
                drawCircle(ghost, w * 0.03f, Offset(w * 0.58f, h * 0.10f))
                drawArc(ghost, 180f, 180f, true, Offset(w * 0.70f, h * 0.35f), Size(w * 0.20f, h * 0.38f))
                drawRect(ghost, Offset(w * 0.71f, h * 0.54f), Size(w * 0.18f, h * 0.46f))

                val light = Path().apply {
                    moveTo(0f, h * 0.80f)
                    cubicTo(w * 0.30f, h * 0.52f, w * 0.60f, h * 0.98f, w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(light, Color(0xFF9ED2A6))

                val white = Path().apply {
                    moveTo(0f, h * 0.86f)
                    cubicTo(w * 0.30f, h * 0.62f, w * 0.60f, h * 1.02f, w, h * 0.84f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(white, PrBg)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) { append("Spot") }
                        withStyle(SpanStyle(color = Color(0xFFA5E3A0))) { append("Wise") }
                    },
                    fontFamily = PrFont, fontWeight = FontWeight.Bold, fontSize = 26.sp
                )
                Surface(
                    onClick = { dialog = "settings" },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(PrGear, "Settings", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFCDE8CF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(PrPerson, "Profile picture", tint = PrGreen, modifier = Modifier.size(58.dp))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = 38.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(PrGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(PrEdit, "Edit picture", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }


        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Text(name, fontFamily = PrFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = PrText)
            Text("SpotWise Member", fontFamily = PrFont, fontWeight = FontWeight.Medium,
                fontSize = 15.sp, color = Color(0xFF555555))
            Spacer(Modifier.height(14.dp))

            Surface(
                onClick = { draft = name; dialog = "edit" },
                shape = RoundedCornerShape(50.dp),
                color = PrMint
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(PrEdit, null, tint = PrGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Edit Profile", fontFamily = PrFont, fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp, color = PrGreen)
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrStatCard(Modifier.weight(1f), PrHeartLine, favorites.toString(), "Favorites")
                PrStatCard(Modifier.weight(1f), PrPin, "0", "Visited Places")
            }

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrMenuRow(PrPerson, "Personal Information") { dialog = "personal" }
                PrMenuRow(PrHeart, "My Favorites", onFavorites)
                PrMenuRow(PrStar, "My Reviews") { dialog = "reviews" }
                PrMenuRow(PrGear, "Settings") { dialog = "settings" }
                PrMenuRow(PrLogout, "Log Out") { dialog = "logout" }
            }

            Spacer(Modifier.height(14.dp))

            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE6F3E6)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(Modifier.size(width = 120.dp, height = 56.dp)) {
                        val w = size.width
                        val h = size.height
                        val g = Color(0xFF6DB57C)
                        val d = Color(0xFF1E6B3A)
                        drawRect(g, Offset(0f, h * 0.8f), Size(w, h * 0.2f))
                        drawCircle(g, w * 0.09f, Offset(w * 0.12f, h * 0.55f))
                        drawCircle(g, w * 0.07f, Offset(w * 0.30f, h * 0.62f))
                        drawRect(d, Offset(w * 0.44f, h * 0.12f), Size(w * 0.07f, h * 0.88f))
                        drawCircle(d, w * 0.045f, Offset(w * 0.475f, h * 0.12f))
                        drawArc(d, 180f, 180f, true, Offset(w * 0.58f, h * 0.38f), Size(w * 0.30f, h * 0.5f))
                        drawRect(d, Offset(w * 0.6f, h * 0.62f), Size(w * 0.26f, h * 0.38f))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Discover the best places\nin Mansoura",
                        fontFamily = PrFont, fontWeight = FontWeight.Medium,
                        fontSize = 13.sp, color = PrGreen, textAlign = TextAlign.End
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(PrPin, null, tint = PrGreen, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }


        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                PrNavItem(PrPerson, "Profile", true) { }
                PrNavItem(PrHeartLine, "Favorites", false, onFavorites)
                PrNavItem(PrHome, "Home", false, onHome)
            }
        }
    }


    if (dialog.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            containerColor = Color.White,
            title = {
                Text(
                    when (dialog) {
                        "edit" -> "Edit Profile"
                        "personal" -> "Personal Information"
                        "reviews" -> "My Reviews"
                        "settings" -> "Settings"
                        else -> "Log Out"
                    },
                    fontFamily = PrFont, fontWeight = FontWeight.Bold, color = PrGreen
                )
            },
            text = {
                when (dialog) {
                    "edit" -> OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = { Text("Your name") },
                        singleLine = true
                    )
                    "personal" -> Column {
                        Text("Name: $name")
                        Spacer(Modifier.height(8.dp))
                        Text("Membership: SpotWise Member")
                    }
                    "reviews" -> Text("You haven't written any reviews yet.")
                    "settings" -> Text("Settings will be available soon.")
                    else -> Text("Are you sure you want to log out?")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when (dialog) {
                        "edit" -> if (draft.isNotBlank()) onSaveName(draft.trim())
                        "logout" -> onLogout()
                    }
                    dialog = ""
                }) {
                    Text(if (dialog == "logout") "Log Out" else "Done", color = PrGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = "" }) { Text("Cancel", color = PrGray) }
            }
        )
    }
}

@Composable
private fun PrStatCard(modifier: Modifier, icon: ImageVector, number: String, label: String) {
    Surface(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = PrGreen, modifier = Modifier.size(28.dp))
            Text(number, fontFamily = PrFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PrText)
            Text(label, fontFamily = PrFont, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = PrGray)
        }
    }
}

@Composable
private fun PrMenuRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = PrGreen, modifier = Modifier.size(26.dp))
            Text(
                title,
                modifier = Modifier.weight(1f).padding(start = 22.dp),
                fontFamily = PrFont, fontWeight = FontWeight.Medium,
                fontSize = 16.sp, color = PrText
            )
            Icon(PrChevron, null, tint = PrGray, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun PrNavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) PrGreen else PrGray
    Column(
        modifier = Modifier
            .width(110.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = color, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            label, fontFamily = PrFont, fontSize = 13.sp, color = color,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.width(80.dp).height(3.dp).clip(CircleShape)
                .background(if (selected) PrGreen else Color.Transparent)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfilePreview() {
    SpotwiseTheme {
        ProfileScreen("Guest User", 0, {}, {}, {}, {})
    }
}