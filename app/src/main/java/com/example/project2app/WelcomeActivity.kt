package com.example.project2app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.ui.theme.GradientPurple
import com.example.project2app.ui.theme.PastelBackground
import android.content.Context

class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved language
        val lang = loadSavedLanguage(this)
        applyLocale(this, lang)

        setContent {
            WelcomeScreen(activity = this)
        }
    }
}

@Composable
fun WelcomeScreen(activity: Activity) {

    val context = LocalContext.current

    var expanded by remember { mutableStateOf(false) }

    // Load label based on saved language
    val savedLang = loadSavedLanguage(activity)
    val currentLang = remember {
        mutableStateOf(
            if (savedLang == "ko") "KO 🇰🇷" else "EN 🇺🇸"
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        PastelBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 300.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(id = R.drawable.chroma),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .height(80.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.welcome_slogan),
                    fontSize = 18.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(30.dp))

                GradientButton(
                    text = stringResource(R.string.welcome_login),
                    gradient = GradientPurple,
                    onClick = {
                        context.startActivity(Intent(context, LoginActivity::class.java))
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, SignUpActivity::class.java))
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp)
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.welcome_signup),
                        fontSize = 18.sp,
                        color = Color(0xFF3C327F)
                    )
                }
            }
        }

        // LANGUAGE DROPDOWN
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 45.dp, end = 20.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            TextButton(
                onClick = { expanded = true },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = currentLang.value,
                    color = Color.Black,
                    fontSize = 14.sp
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("EN 🇺🇸") },
                    onClick = {
                        saveLanguage(activity, "en")
                        currentLang.value = "EN 🇺🇸"
                        restartActivity(activity)
                    }
                )
                DropdownMenuItem(
                    text = { Text("KO 🇰🇷") },
                    onClick = {
                        saveLanguage(activity, "ko")
                        currentLang.value = "KO 🇰🇷"
                        restartActivity(activity)
                    }
                )
            }
        }
    }
}

// BUTTON
@Composable
fun GradientButton(
    text: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(gradient)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            color = Color.White
        )
    }
}

// LANGUAGE STORAGE
fun saveLanguage(activity: Activity, lang: String) {
    val prefs = activity.getSharedPreferences("app_lang", Context.MODE_PRIVATE)
    prefs.edit().putString("lang", lang).apply()
}

fun loadSavedLanguage(activity: Activity): String {
    val prefs = activity.getSharedPreferences("app_lang", Context.MODE_PRIVATE)
    return prefs.getString("lang", "en") ?: "en"
}

fun applyLocale(activity: Activity, languageCode: String) {
    val resources = activity.resources
    val config = resources.configuration
    val locale = java.util.Locale(languageCode)

    java.util.Locale.setDefault(locale)
    config.setLocale(locale)
    resources.updateConfiguration(config, resources.displayMetrics)
}

fun restartActivity(activity: Activity) {
    activity.recreate()
}