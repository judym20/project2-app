package com.example.project2app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2app.ui.theme.PastelBackground
import java.io.InputStream

class PickColorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uriString = intent.getStringExtra("photoUri")
        val uri = uriString?.let { Uri.parse(it) }

        if (uri == null) {
            setContent { Text(stringResource(R.string.error_no_photo)) }
            return
        }

        val bitmap = loadBitmapFromUri(uri)
        if (bitmap == null) {
            setContent { Text(stringResource(R.string.error_load_image)) }
            return
        }

        setContent {
            PickColorScreen(
                photoBitmap = bitmap,
                onNext = { selectedInt ->
                    val intent = Intent(this, AnalyzingActivity::class.java)
                    intent.putExtra("selectedColor", selectedInt)
                    intent.putExtra("photoUri", uri.toString())
                    startActivity(intent)
                },
                onBack = { finish() }
            )
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        var inputStream: InputStream? = null
        return try {
            inputStream = contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } finally {
            inputStream?.close()
        }
    }
}

@Composable
fun PickColorScreen(
    photoBitmap: Bitmap,
    onNext: (Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedColor by remember { mutableStateOf<Color?>(null) }
    var selectedPixelInt by remember { mutableIntStateOf(0) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    var tapOffset by remember { mutableStateOf<Offset?>(null) }

    val headerGradient = Brush.horizontalGradient(
        listOf(
            Color(0xFF1A144C),
            Color(0xFF302A73),
            Color(0xFF3C327F),
            Color(0xFF1F3A4C)
        )
    )

    PastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(top = 55.dp, bottom = 25.dp)
            ) {
                Text(
                    text = stringResource(R.string.step_three_title),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // INSTRUCTIONS
            Text(
                text = stringResource(R.string.pick_color_instructions),
                fontSize = 19.sp,
                lineHeight = 26.sp,
                color = Color.Black,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // IMAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Image(
                    bitmap = photoBitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .aspectRatio(3f / 4f)
                        .onGloballyPositioned { coords ->
                            imageSize = coords.size
                        }
                        .pointerInput(photoBitmap) {
                            detectTapGestures { offset ->
                                tapOffset = offset

                                val xRatio = offset.x / imageSize.width.toFloat()
                                val yRatio = offset.y / imageSize.height.toFloat()

                                val bmpX = (xRatio * photoBitmap.width)
                                    .toInt()
                                    .coerceIn(0, photoBitmap.width - 1)

                                val bmpY = (yRatio * photoBitmap.height)
                                    .toInt()
                                    .coerceIn(0, photoBitmap.height - 1)

                                val pixel = photoBitmap.getPixel(bmpX, bmpY)

                                selectedPixelInt = pixel
                                selectedColor = Color(pixel)
                            }
                        }
                )

                // SELECTED COLOR BUBBLE
                if (tapOffset != null && selectedColor != null) {
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (tapOffset!!.x /
                                        LocalContext.current.resources.displayMetrics.density - 13).dp,
                                y = (tapOffset!!.y /
                                        LocalContext.current.resources.displayMetrics.density - 13).dp
                            )
                            .size(26.dp)
                            .background(selectedColor!!, CircleShape)
                            .border(3.dp, Color.White, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            // SELECTED COLOR LABEL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.selected_color_label),
                    fontSize = 19.sp
                )

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(selectedColor ?: Color.Transparent, RoundedCornerShape(6.dp))
                        .border(2.dp, Color.Black, RoundedCornerShape(6.dp))
                )
            }

            Spacer(Modifier.height(30.dp))

            // BUTTONS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        text = stringResource(R.string.back_button),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .shadow(10.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(headerGradient)
                        .clickable {
                            if (selectedPixelInt != 0) onNext(selectedPixelInt)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.next_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}