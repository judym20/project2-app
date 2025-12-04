package com.example.project2app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.ui.theme.PastelBackground

class SetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SetupScreen(
                onOpenCamera = {
                    startActivity(Intent(this, CameraCaptureActivity::class.java))
                }
            )
        }
    }
}

@Composable
fun SetupScreen(onOpenCamera: () -> Unit) {

    val headerGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF1A144C),
            Color(0xFF302A73),
            Color(0xFF3C327F),
            Color(0xFF1F3A4C)
        )
    )

    val GoodGreen = Color(0xFF00876A)
    val BadRed = Color(0xFFB43636)
    val sectionSpacing = 24.dp

    PastelBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(top = 55.dp, bottom = 25.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.step_one_title),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(Modifier.height(sectionSpacing))

            // IMAGE
            Image(
                painter = painterResource(id = R.drawable.step1_image),
                contentDescription = stringResource(id = R.string.step1_image_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .aspectRatio(4f / 3f)
            )

            Spacer(Modifier.height(sectionSpacing))

            // GOOD LIST
            Text(
                text = stringResource(id = R.string.best_results_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(14.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {

                val goodList = listOf(
                    stringResource(R.string.good_tip1),
                    stringResource(R.string.good_tip2),
                    stringResource(R.string.good_tip3),
                    stringResource(R.string.good_tip4)
                )

                goodList.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = GoodGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(text = item, fontSize = 17.sp)
                    }
                }
            }

            Spacer(Modifier.height(sectionSpacing))

            // BAD LIST
            Text(
                text = stringResource(id = R.string.avoid_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(14.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {

                val badList = listOf(
                    stringResource(R.string.bad_tip1),
                    stringResource(R.string.bad_tip2),
                    stringResource(R.string.bad_tip3)
                )

                badList.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = BadRed,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(text = item, fontSize = 17.sp)
                    }
                }
            }

            Spacer(Modifier.height(sectionSpacing))

            // BUTTON
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GradientCameraButton(onClick = onOpenCamera, headerGradient = headerGradient)
            }

            Spacer(Modifier.height(sectionSpacing))
        }
    }
}

@Composable
fun GradientCameraButton(onClick: () -> Unit, headerGradient: Brush) {
    Box(
        modifier = Modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false
            )
            .background(headerGradient, RoundedCornerShape(28.dp))
            .clickable { onClick() }
            .padding(horizontal = 40.dp, vertical = 16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.open_camera_button),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}