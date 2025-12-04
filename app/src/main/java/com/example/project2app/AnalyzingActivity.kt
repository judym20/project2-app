package com.example.project2app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.rememberAsyncImagePainter
import com.example.project2app.net.ColorSeasonClient
import com.example.project2app.net.HexRequest
import com.example.project2app.net.HexResponse
import com.example.project2app.ui.theme.PastelBackground
import kotlinx.coroutines.delay
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AnalyzingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val selectedColorInt = intent.getIntExtra("selectedColor", 0)
        val photoUriString = intent.getStringExtra("photoUri")
        val photoUri = photoUriString?.toUri()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    AnalyzingScreen(
                        photoUri = photoUri,
                        selectedColorInt = selectedColorInt
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyzingScreen(
    photoUri: Uri?,
    selectedColorInt: Int
) {
    val context = LocalContext.current

    var rawProgress by remember { mutableFloatStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(250),
        label = "progressAnim"
    )

    var hueChecked by remember { mutableStateOf(false) }
    var valueChecked by remember { mutableStateOf(false) }
    var toneChecked by remember { mutableStateOf(false) }

    // PROGRESS AND API LOGIC
    LaunchedEffect(Unit) {

        val totalMs = 4500L
        val stepMs = 50L
        val steps = (totalMs / stepMs).toInt()

        for (i in 0..steps) {
            rawProgress = i / steps.toFloat()
            val elapsed = i * stepMs

            if (elapsed >= 800L) hueChecked = true
            if (elapsed >= 2300L) valueChecked = true
            if (elapsed >= 3800L) toneChecked = true

            delay(stepMs)
        }

        delay(600L)

        // Convert ARGB to Hex
        val r = (selectedColorInt shr 16) and 0xFF
        val g = (selectedColorInt shr 8) and 0xFF
        val b = selectedColorInt and 0xFF
        val cleanHex = String.format("#%02X%02X%02X", r, g, b)

        // API CALL
        ColorSeasonClient.api.analyzeHex(cleanHex, HexRequest(cleanHex))
            .enqueue(object : Callback<HexResponse> {

                override fun onResponse(call: Call<HexResponse>, response: Response<HexResponse>) {
                    val season = response.body()?.result?.colorSeason ?: "Unknown"
                    val intent = Intent(context, ResultsActivity::class.java)
                    intent.putExtra("detectedSeason", season)
                    context.startActivity(intent)
                }

                override fun onFailure(call: Call<HexResponse>, t: Throwable) {
                    val intent = Intent(context, ResultsActivity::class.java)
                    intent.putExtra("detectedSeason", "Unknown")
                    context.startActivity(intent)
                }
            })
    }

    // UI
    PastelBackground {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {

            // IMAGE
            photoUri?.let {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.65f)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xFFE9E5F4))
                                )
                            )
                    )
                }
            }

            // ANALYSIS PANEL
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.35f)
                    .padding(horizontal = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.analyzing_title),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A144C)
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6A5ACD)
                )

                Spacer(Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Color(0xFF6A5ACD),
                    trackColor = Color(0xFFD8D2F3)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.analyzing_wait),
                    fontSize = 16.sp,
                    color = Color(0xFF555555)
                )

                Spacer(Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnalysisBubbleItem(stringResource(R.string.analysis_hue), hueChecked)
                    Spacer(Modifier.height(16.dp))
                    AnalysisBubbleItem(stringResource(R.string.analysis_value), valueChecked)
                    Spacer(Modifier.height(16.dp))
                    AnalysisBubbleItem(stringResource(R.string.analysis_tone), toneChecked)
                }
            }
        }
    }
}

@Composable
fun AnalysisBubbleItem(label: String, checked: Boolean) {
    val activeColor = Color(0xFF302A73)
    val inactiveCircle = Color(0xFFD3CCEE)
    val inactiveText = Color(0xFFB3B3B3)

    val circleColor by animateColorAsState(
        targetValue = if (checked) activeColor else inactiveCircle,
        animationSpec = tween(300),
        label = "circleAnim"
    )

    val textColor by animateColorAsState(
        targetValue = if (checked) activeColor else inactiveText,
        animationSpec = tween(300),
        label = "textAnim"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Text(
            text = label,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}