package com.example.spotwise

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BrandGreen = Color(0xFF2E9E6E)
val ScreenBg = Color(0xFFF1F8F4)
val FieldBg = Color(0xFFFFFFFF)

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoginScreen(
                onLogin = { _, _ ->
                    // لسه مفيش تحقق حقيقي، بيفتح الخريطة على طول
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            )
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = FieldBg,
        unfocusedContainerColor = FieldBg,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(64.dp))
        Image(
            painter = painterResource(R.drawable.location_pin),
            contentDescription = null,
            modifier = Modifier.width(64.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("SpotWise", fontFamily = Poppins, fontWeight = FontWeight.Bold,
            fontSize = 28.sp, color = BrandGreen)
        Spacer(Modifier.height(16.dp))
        Text("!Welcome Back", fontFamily = Poppins, fontWeight = FontWeight.Bold,
            fontSize = 22.sp, color = DarkGreen)
        Spacer(Modifier.height(4.dp))
        Text("Login to continue", fontFamily = Poppins, fontWeight = FontWeight.Medium,
            fontSize = 14.sp, color = DarkGreen)
        Spacer(Modifier.height(28.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Email Address", fontFamily = Poppins) },
            leadingIcon = { Image(painterResource(R.drawable.ic_email), contentDescription = null, modifier = Modifier.size(20.dp)) },            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(16.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Password", fontFamily = Poppins) },
            leadingIcon = { Image(painterResource(R.drawable.ic_lock), contentDescription = null, modifier = Modifier.size(20.dp)) },
            trailingIcon = { Image(painterResource(R.drawable.ic_eye), contentDescription = null, modifier = Modifier.size(22.dp).clickable { showPassword = !showPassword }) },
            visualTransformation = if (showPassword) VisualTransformation.None
            else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = BrandGreen)
            )
            Text("Remember Me", fontFamily = Poppins, fontWeight = FontWeight.Medium,
                fontSize = 13.sp, color = DarkGreen)
            Spacer(Modifier.weight(1f))
            Text("Forget Password?", fontFamily = Poppins, fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp, color = BrandGreen,
                modifier = Modifier.clickable { /* لسه */ })
        }
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { onLogin(email, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
        ) {
            Text("Login", fontFamily = Poppins, fontWeight = FontWeight.Bold,
                fontSize = 18.sp, color = Color.White)
        }
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFB8C7BF)))
            Text("  or  ", fontFamily = Poppins, fontSize = 13.sp, color = DarkGreen)
            Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFB8C7BF)))
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            listOf(R.drawable.ic_google, R.drawable.ic_facebook, R.drawable.ic_apple).forEach { icon ->
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(FieldBg)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp))
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(onLogin = { _, _ -> })
}