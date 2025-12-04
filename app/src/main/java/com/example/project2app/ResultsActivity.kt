package com.example.project2app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.model.AllSeasons
import com.example.project2app.model.SeasonData
import com.example.project2app.ui.theme.PastelBackground
import com.example.project2app.data.SeasonResult
import com.example.project2app.data.SeasonRepository

@Composable
fun ResultsScreen(
    seasonName: String,
    onSave: (SeasonResult) -> Unit,
    onDashboard: () -> Unit,
    onRetake: () -> Unit
) {
    val seasonData: SeasonData? = AllSeasons.seasons[seasonName]
    var saved by remember { mutableStateOf(false) }

    PastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // WHITE CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(28.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.results_title),   // "Your Results:"
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = stringResource(R.string.results_you_are, seasonName),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF5A4ACF)
                    )

                    Spacer(Modifier.height(30.dp))

                    Box(
                        modifier = Modifier
                            .width(200.dp)
                            .height(1.5.dp)
                            .background(Color(0xFFCCCCCC))
                    )

                    Spacer(Modifier.height(40.dp))

                    // COLOR PALETTE
                    if (seasonData != null) {
                        Text(
                            text = stringResource(R.string.results_palette_label),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(Modifier.height(18.dp))

                        val row1 = seasonData.palette.take(4)
                        val row2 = seasonData.palette.takeLast(4)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row1.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row2.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                )
                            }
                        }

                        Spacer(Modifier.height(38.dp))

                        Text(
                            text = stringResource(R.string.results_look_for),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = seasonData.lookFor,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = Color.DarkGray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                        )

                        Spacer(Modifier.height(34.dp))

                        Text(
                            text = stringResource(R.string.results_avoid),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = seasonData.avoid,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = Color.DarkGray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                        )
                    }

                    Spacer(Modifier.height(70.dp))

                    // RETAKE
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.results_not_happy),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = Color.DarkGray
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = stringResource(R.string.results_retake),
                            color = Color(0xFF5A4ACF),
                            fontSize = 15.sp,
                            textDecoration = TextDecoration.Underline,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.clickable { onRetake() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // BOTTOM BUTTONS
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedButton(
                    onClick = {
                        saved = true
                        val result = SeasonResult(
                            seasonName = seasonData?.seasonName ?: "",
                            lookFor = seasonData?.lookFor ?: "",
                            avoid = seasonData?.avoid ?: "",
                            palette = seasonData?.palette ?: emptyList()
                        )
                        onSave(result)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Text(
                        stringResource(R.string.results_save),
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                }

                Spacer(Modifier.height(16.dp))

                // GO TO DASHBOARD
                val gradient = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF1A144C),
                        Color(0xFF302A73),
                        Color(0xFF3C327F),
                        Color(0xFF1F3A4C)
                    )
                )

                Button(
                    onClick = onDashboard,
                    enabled = saved,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(30.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                if (saved) gradient
                                else Brush.horizontalGradient(
                                    listOf(Color.LightGray, Color.Gray)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.results_dashboard),
                            fontSize = 18.sp,
                            color = if (saved) Color.White else Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

class ResultsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val seasonName = intent.getStringExtra("detectedSeason") ?: "Unknown"

        setContent {
            ResultsScreen(
                seasonName = seasonName,
                onSave = { result ->
                    AppPreferences.saveSeason(this, seasonName)
                    SeasonRepository.saveResult(result)
                },
                onDashboard = {
                    val intent = Intent(this, DashboardActivity::class.java)
                    startActivity(intent)
                    finish()
                },
                onRetake = {
                    val intent = Intent(this, SetupActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            )
        }
    }
}