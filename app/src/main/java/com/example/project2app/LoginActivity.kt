package com.example.project2app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.auth.UserPrefs
import com.example.project2app.ui.theme.GradientPurple
import com.example.project2app.ui.theme.PastelBackground
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // Auto-login if user checked "remember me"
        if (auth.currentUser != null && UserPrefs.remember(this)) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        setContent {
            LoginScreen(
                rememberedEmail = UserPrefs.getEmail(this) ?: "",
                rememberedPass = UserPrefs.getPassword(this) ?: "",
                remembered = UserPrefs.remember(this),
                onSignupClick = {
                    startActivity(Intent(this, SignUpActivity::class.java))
                },
                onLogin = { email, password, remember ->
                    loginUser(email, password, remember)
                }
            )
        }
    }

    private fun loginUser(email: String, password: String, remember: Boolean) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                AppPreferences.clearSeason(this)

                if (remember) {
                    UserPrefs.saveCredentials(this, email, password)
                } else {
                    UserPrefs.clearCredentials(this)
                }

                Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
    }
}

@Composable
fun LoginScreen(
    rememberedEmail: String,
    rememberedPass: String,
    remembered: Boolean,
    onSignupClick: () -> Unit,
    onLogin: (String, String, Boolean) -> Unit
) {
    var email by remember { mutableStateOf(rememberedEmail) }
    var password by remember { mutableStateOf(rememberedPass) }
    var rememberMe by remember { mutableStateOf(remembered) }

    val isFormValid = email.isNotBlank() && password.isNotBlank()

    PastelBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // TITLE
            Text(
                text = stringResource(R.string.login_welcome_back),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A144C)
            )

            Spacer(Modifier.height(28.dp))

            // WHITE CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White)
                    .padding(26.dp)
            ) {

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.email_hint)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.password_hint)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it }
                        )
                        Text(stringResource(R.string.remember_me), color = Color.DarkGray)
                    }

                    Spacer(Modifier.height(24.dp))

                    // LOGIN BUTTON
                    Button(
                        onClick = { onLogin(email, password, rememberMe) },
                        enabled = isFormValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isFormValid)
                                        GradientPurple
                                    else Brush.horizontalGradient(listOf(Color.LightGray, Color.Gray))
                                )
                                .clip(RoundedCornerShape(30.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                stringResource(R.string.login_button_label).uppercase(),
                                color = if (isFormValid) Color.White else Color.DarkGray,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            TextButton(onClick = onSignupClick) {
                Row {
                    Text(
                        stringResource(R.string.no_account_question) + " ",
                        color = Color(0xFF5A4ACF),
                        fontSize = 16.sp
                    )
                    Text(
                        stringResource(R.string.no_account_action),
                        color = Color(0xFF5A4ACF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}