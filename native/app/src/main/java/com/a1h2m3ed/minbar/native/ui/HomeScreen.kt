package com.a1h2m3ed.minbar.native.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.a1h2m3ed.minbar.native.data.Content

@Composable
fun HomeScreen(onOpenSheikhs: () -> Unit, onOpenSermons: () -> Unit) {
    Content.load(LocalContext.current)
    val ayah = Content.ayat.firstOrNull()

    StageBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Enter(delayMs = 60, durationMs = 350, fromY = 14) {
                Box(Modifier.fillMaxWidth().height(84.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircleIcon(Icons.Filled.MoreVert) {}
                        CircleIcon(Icons.Filled.Search) {}
                    }
                    Text(
                        "منبر البيان",
                        style = PageTitle,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Enter(delayMs = 120) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(226.dp)
                        .glass(RCardXl)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Ornament()
                    Spacer(Modifier.height(14.dp))
                    Text(
                        ayah?.text ?: "",
                        style = AyahHome,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        ayah?.ref ?: "",
                        fontFamily = Ui,
                        fontSize = 11.sp,
                        color = GoldLabel,
                        modifier = Modifier
                            .border(1.dp, Color(0x59D4A84F), RPill)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Enter(delayMs = 200) {
                RowCard(Icons.Filled.Person, "سيرة المشايخ", "ثمانية من علماء الأمة", onOpenSheikhs)
            }
            Spacer(Modifier.height(14.dp))
            Enter(delayMs = 280) {
                RowCard(Icons.Filled.PlayArrow, "الخطب", "خواطر ودروس مسموعة", onOpenSermons)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun Ornament() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(70.dp)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color(0x00D4A84F), Color(0x80D4A84F))))
        )
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(5.dp).background(GoldAccent, CircleShape))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .width(70.dp)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color(0x80D4A84F), Color(0x00D4A84F))))
        )
    }
}

@Composable
private fun CircleIcon(icon: ImageVector, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(36.dp)
            .pressedTransform(src)
            .glass(CircleShape, Color(0x33FFFFFF))
            .clickable(interactionSource = src, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = GoldIcon, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun RowCard(icon: ImageVector, title: String, sub: String, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .pressedTransform(src)
            .height(132.dp)
            .glass(RCardLg)
            .clickable(interactionSource = src, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(56.dp)
                .background(Brush.verticalGradient(listOf(CreamTop, CreamBottom)), RCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = TextOnCream, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = RowTitle)
            Text(sub, style = RowSub)
        }
        Icon(Icons.Filled.KeyboardArrowLeft, null, tint = Color(0x99D4A84F), modifier = Modifier.size(22.dp))
    }
}
