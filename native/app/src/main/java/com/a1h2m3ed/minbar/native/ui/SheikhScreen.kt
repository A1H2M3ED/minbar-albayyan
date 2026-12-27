package com.a1h2m3ed.minbar.native.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.a1h2m3ed.minbar.native.R
import com.a1h2m3ed.minbar.native.data.Content

fun sheikhDrawable(img: String): Int = when {
    img.contains("sharaawi") -> R.drawable.sharaawi
    img.contains("uthaymeen") -> R.drawable.uthaymeen
    img.contains("kishk") -> R.drawable.kishk
    img.contains("nabulsi") -> R.drawable.nabulsi
    img.contains("hawini") -> R.drawable.hawini
    else -> R.drawable.logo
}

@Composable
fun SheikhScreen(index: Int, onBack: () -> Unit) {
    Content.load(LocalContext.current)
    val sheikh = Content.sheikhs.getOrNull(index) ?: return

    // rects.json / 05-sheikh-sharaawi: هيدر ٠..٨٤، بلوك البطل ٣٦..٣٣٢ (٣٧٦ عرض)، الصورة ١٨٦
    StageBackground {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(36.dp))

                Enter(delayMs = 40) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(sheikhDrawable(sheikh.img)),
                            contentDescription = sheikh.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(186.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, GoldAccent, CircleShape)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(sheikh.name, style = SheikhNamePage, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Text(sheikh.short, fontFamily = Ui, fontSize = 12.sp, color = TextMuted)
                    }
                }

                Spacer(Modifier.height(20.dp))

                sheikh.sections.forEachIndexed { i, section ->
                    Enter(delayMs = 120 + i * 80, fromY = 18) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .glass(RCard)
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            Text(section.title, style = BioHeading, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Text(section.body, style = Body, textAlign = TextAlign.Start)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(24.dp))
            }

            // الهيدر ثابت فوق المحتوى (MOTION-SPEC §٦)
            val src = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 24.dp, end = 18.dp)
                    .size(36.dp)
                    .pressedTransform(src)
                    .glass(CircleShape, Color(0x33FFFFFF))
                    .clickable(interactionSource = src, indication = null, onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.KeyboardArrowRight, "رجوع", tint = GoldIcon, modifier = Modifier.size(20.dp))
            }
        }
    }
}
