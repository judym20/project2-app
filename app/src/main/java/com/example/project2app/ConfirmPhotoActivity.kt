package com.example.project2app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.project2app.ui.theme.PastelBackground
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class ConfirmPhotoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uriString = intent.getStringExtra("photoUri")
        val photoUri = uriString?.toUri()

        setContent {
            if (photoUri != null) {
                ConfirmPhotoScreen(
                    photoUri = photoUri,
                    loadBitmap = { uri -> loadCorrectlyOrientedBitmap(uri, this) },
                    onRetake = { finish() },
                    onConfirm = { correctedBitmap ->
                        val rotatedUri = saveBitmapToCache(this, correctedBitmap)
                        val intent = Intent(this, PickColorActivity::class.java)
                        intent.putExtra("photoUri", rotatedUri.toString())
                        startActivity(intent)
                    }
                )
            } else {
                Text(stringResource(R.string.error_no_image_received))
            }
        }
    }
}

private fun loadCorrectlyOrientedBitmap(uri: Uri, context: Context): Bitmap? {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return null
    val exif = ExifInterface(inputStream)

    val rotation = when (
        exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
    ) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

    inputStream.close()

    val bitmap = BitmapFactory.decodeFile(uri.path) ?: return null

    if (rotation == 0f) return bitmap

    return Bitmap.createBitmap(
        bitmap, 0, 0, bitmap.width, bitmap.height,
        Matrix().apply { postRotate(rotation) },
        true
    )
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(java.util.Date())
    val file = File(context.cacheDir, "rotated_$timestamp.jpg")

    file.outputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
    }

    return Uri.fromFile(file)
}

@Composable
fun ConfirmPhotoScreen(
    photoUri: Uri,
    loadBitmap: (Uri) -> Bitmap?,
    onRetake: () -> Unit,
    onConfirm: (Bitmap) -> Unit
) {
    val correctedBitmap by produceState<Bitmap?>(initialValue = null, photoUri) {
        value = loadBitmap(photoUri)
    }

    PastelBackground {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // HEADER
            val headerGradient = Brush.horizontalGradient(
                listOf(
                    Color(0xFF1A144C),
                    Color(0xFF302A73),
                    Color(0xFF3C327F),
                    Color(0xFF1F3A4C)
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(top = 55.dp, bottom = 25.dp)
            ) {
                Text(
                    text = stringResource(R.string.step_two_title),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // PHOTO
            correctedBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .aspectRatio(2f / 3f),
                    contentScale = ContentScale.Crop
                )
            }

            // DESCRIPTION
            Text(
                text = stringResource(R.string.confirm_photo_instructions),
                fontSize = 19.sp,
                lineHeight = 26.sp,
                color = Color.Black,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            // BUTTONS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onRetake,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        text = stringResource(R.string.retake_button),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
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
                            correctedBitmap?.let { bmp -> onConfirm(bmp) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.confirm_button),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}