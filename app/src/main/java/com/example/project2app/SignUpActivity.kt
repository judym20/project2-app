package com.example.project2app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.ui.theme.GradientPurple
import com.example.project2app.ui.theme.PastelBackground
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        setContent {
            SignupScreen(
                onSignup = { email, pass, confirm ->
                    createUser(email, pass, confirm)
                },
                onLoginClick = {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            )
        }
    }

    private fun createUser(email: String, password: String, confirm: String) {

        if (password != confirm) {
            Toast.makeText(this, getString(R.string.error_passwords_not_match), Toast.LENGTH_LONG).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                AppPreferences.clearSeason(this)

                Toast.makeText(this, getString(R.string.account_created), Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
    }
}

@Composable
fun SignupScreen(
    onSignup: (String, String, String) -> Unit,
    onLoginClick: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    val passwordsMatch = pass == confirmPass
    val isFormValid = email.isNotBlank() &&
            pass.isNotBlank() &&
            confirmPass.isNotBlank() &&
            passwordsMatch


    Box(modifier = Modifier.fillMaxSize()) {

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
                    text = stringResource(id = R.string.signup_title),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A144C)
                )

                Spacer(Modifier.height(28.dp))

                // FORM CARD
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
                            value = pass,
                            onValueChange = { pass = it },
                            label = { Text(stringResource(R.string.password_hint)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPass,
                            onValueChange = { confirmPass = it },
                            label = { Text(stringResource(R.string.confirm_password_hint)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!passwordsMatch && confirmPass.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.error_passwords_not_match),
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        // CREATE ACCOUNT BUTTON
                        Button(
                            onClick = { onSignup(email, pass, confirmPass) },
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
                                    stringResource(R.string.signup_button),
                                    color = if (isFormValid) Color.White else Color.DarkGray,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // FOOTER LINK
                TextButton(onClick = onLoginClick) {
                    Row {
                        Text(
                            text = stringResource(R.string.yes_account_question),
                            color = Color(0xFF5A4ACF),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.yes_account_action),
                            color = Color(0xFF5A4ACF),
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}