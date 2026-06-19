package com.wake.ritual

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@Composable
fun WakeApp() {
    val context = LocalContext.current
    var selectedHour by remember { mutableStateOf(7) }
    var selectedMinute by remember { mutableStateOf(0) }
    var isAlarmSet by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val gradientTop = animateColorAsState(
        targetValue = if (selectedHour in 5..8) Color(0xFFFF9A76) else Color(0xFF1A1A2E),
        label = "top"
    )
    val gradientBottom = animateColorAsState(
        targetValue = if (selectedHour in 5..8) Color(0xFFFFD1A0) else Color(0xFF16213E),
        label = "bottom"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(gradientTop.value, gradientBottom.value)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format("%02d:%02d", selectedHour, selectedMinute),
                    color = Color.White,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Thin
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("◀", color = Color.White, fontSize = 28.sp,
                    modifier = Modifier.clickable { selectedHour = (selectedHour - 1 + 24) % 24 }.padding(16.dp))
                Text(String.format("%02d", selectedHour), color = Color.White, fontSize = 40.sp)
                Text("▶", color = Color.White, fontSize = 28.sp,
                    modifier = Modifier.clickable { selectedHour = (selectedHour + 1) % 24 }.padding(16.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("◀", color = Color.White, fontSize = 28.sp,
                    modifier = Modifier.clickable { selectedMinute = (selectedMinute - 5 + 60) % 60 }.padding(16.dp))
                Text(String.format("%02d", selectedMinute), color = Color.White, fontSize = 40.sp)
                Text("▶", color = Color.White, fontSize = 28.sp,
                    modifier = Modifier.clickable { selectedMinute = (selectedMinute + 5) % 60 }.padding(16.dp))
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    setAlarm(context, selectedHour, selectedMinute)
                    isAlarmSet = true
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f))
            ) {
                Text("✨ Поставить", color = Color.White, fontSize = 20.sp)
            }
        }
    }
}

fun setAlarm(context: Context, hour: Int, minute: Int) {
    val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
        putExtra(AlarmClock.EXTRA_HOUR, hour)
        putExtra(AlarmClock.EXTRA_MINUTES, minute)
        putExtra(AlarmClock.EXTRA_MESSAGE, "Время пробуждения 🌅")
    }
    context.startActivity(intent)
}