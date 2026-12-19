package com.example.mydigitalclock

import android.os.Bundle
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ClockScreen()
        }
    }

    @Composable
    fun ClockScreen() {

        var currentTime by remember {
            mutableStateOf(Date())
        }

        var batteryLevel by remember {
            mutableIntStateOf(0)
        }

        var charging by remember {
            mutableStateOf(false)
        }

        LaunchedEffect(Unit) {
            while (true) {
                currentTime = Date()

                val batteryIntent = registerReceiver(
                    null,
                    IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                )

                batteryIntent?.let {
                    val level = it.getIntExtra(
                        BatteryManager.EXTRA_LEVEL, 0
                    )
                    val scale = it.getIntExtra(
                        BatteryManager.EXTRA_SCALE, 100
                    )

                    batteryLevel =
                        if (scale > 0) level * 100 / scale else 0

                    val status = it.getIntExtra(
                        BatteryManager.EXTRA_STATUS, -1
                    )

                    charging =
                        status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                }

                delay(1000)
            }
        }

        val dateText = SimpleDateFormat(
            "yyyy年M月d日 (E)",
            Locale.JAPAN
        ).format(currentTime)

        val timeText = SimpleDateFormat(
            "h:mm",
            Locale.JAPAN
        ).format(currentTime)

        val amPm = SimpleDateFormat(
            "a",
            Locale.JAPAN
        ).format(currentTime)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF303030))
                .padding(24.dp)
        ) {

            Text(
                text = dateText,
                color = Color.White,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = amPm,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.width(18.dp))

                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 76.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = (if (charging) "⚡ 充電中  " else "🔋 ") +
                        "バッテリー：${batteryLevel}%",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}