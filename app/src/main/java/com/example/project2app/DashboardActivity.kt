package com.example.project2app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.data.SeasonResult
import com.example.project2app.ui.theme.PastelBackground
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var seasonResult by remember { mutableStateOf<SeasonResult?>(null) }

            // Load saved data from Firebase
            LaunchedEffect(Unit) {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    FirebaseDatabase.getInstance().reference
                        .child("users")
                        .child(uid)
                        .child("seasonResult")
                        .get()
                        .addOnSuccessListener { snap ->
                            seasonResult = snap.getValue(SeasonResult::class.java)
                        }
                }
            }

            DashboardScreen(
                seasonResult = seasonResult,
                onBegin = {
                    startActivity(Intent(this, SetupActivity::class.java))
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, WelcomeActivity::class.java))
                    finish()
                }
            )
        }
    }
}

@Composable
fun DashboardScreen(
    seasonResult: SeasonResult?,
    onBegin: () -> Unit,
    onLogout: () -> Unit
) {

    val headerGradient = Brush.horizontalGradient(
        listOf(
            Color(0xFF1A144C),
            Color(0xFF302A73),
            Color(0xFF3C327F),
            Color(0xFF1F3A4C)
        )
    )

    PastelBackground {

        Column(modifier = Modifier.fillMaxSize()) {

            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(top = 55.dp, bottom = 25.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title
                    Text(
                        text = stringResource(id = R.string.dashboard_title),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp)
                    )

                    // Logout icon
                    Icon(
                        painter = painterResource(id = R.drawable.ic_logout),
                        contentDescription = "Logout",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(end = 20.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { onLogout() }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))


            // DASHBOARD IMAGE
            Image(
                painter = painterResource(id = R.drawable.dashboard_pic),
                contentDescription = "Dashboard image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.my_color_season),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp)
            )

            Spacer(Modifier.height(16.dp))


            // IF USER HAS NOT TAKEN ANALYSIS
            if (seasonResult == null) {

                Card(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = stringResource(id = R.string.todo_take_assessment),
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(Modifier.height(20.dp))

                        val gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF1A144C), Color(0xFF3C327F))
                        )

                        Button(
                            onClick = onBegin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(gradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(id = R.string.begin_button),
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                return@Column
            }

            // IF USER HAS RESULTS

            Card(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 32.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = seasonResult.seasonName,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5A4ACF)
                    )

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(1.4.dp)
                            .background(Color.LightGray)
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = stringResource(id = R.string.what_to_look_for),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = seasonResult.lookFor,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = stringResource(id = R.string.what_to_avoid),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = seasonResult.avoid,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = Color.DarkGray
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = stringResource(id = R.string.palette_colors),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        seasonResult.palette.take(4).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        seasonResult.palette.takeLast(4).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                            )
                        }
                    }
                }
            }
        }
    }
}