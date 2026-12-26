package com.shuvo.banglishtrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LevelData(
    val level: Int,
    val prompt: String,
    val hint: String,
    val lines: List<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BanglishTrainerScreen()
            }
        }
    }
}

@Composable
fun BanglishTrainerScreen() {
    val levels = remember {
        listOf(
            LevelData(1, "তুমি কি করো", "tumi = তুমি, ki = কি, koro = করো", listOf("tumi ki koro", "ami bari jabo")),
            LevelData(11, "আজকে আবহাওয়া ভালো", "ajke = আজকে, bhalo = ভালো", listOf("ajke weather bhalo", "ami banglish shikhi", "tumi kothay jao")),
            LevelData(95, "দীর্ঘ অনুশীলন মোড", "ধাপে ধাপে বড় প্যারাগ্রাফ", List(10) { i -> "line ${i + 1} banglish practice" })
        )
    }

    var levelIndex by remember { mutableIntStateOf(0) }
    var typedText by remember { mutableStateOf("") }

    val currentLevel = levels[levelIndex]
    val visibleLines = currentLevel.lines.take(2)
    val targetLine = visibleLines.joinToString(" ")

    val highlightedTarget = buildAnnotatedString {
        targetLine.forEachIndexed { idx, ch ->
            val color = when {
                idx >= typedText.length -> Color.Gray
                typedText[idx] == ch -> Color(0xFF1B5E20)
                else -> Color(0xFFC62828)
            }
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
                append(ch)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Level ${currentLevel.level} / 150", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(currentLevel.prompt, fontSize = 24.sp)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(highlightedTarget, fontSize = 20.sp)
                Spacer(Modifier.height(6.dp))
                Text("হিন্ট: ${currentLevel.hint}", fontSize = 13.sp, color = Color.DarkGray)
            }
        }

        OutlinedTextField(
            value = typedText,
            onValueChange = { input ->
                typedText = input.filter {
                    it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' ||
                        it == ' ' || it == '\'' || it == ',' || it == '.' || it == '?'
                }
            },
            label = { Text("এখানে শুধু ইংরেজি/Banglish লেখো") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            maxLines = 2
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                typedText = ""
                levelIndex = (levelIndex + 1) % levels.size
            }) {
                Text("Next Level")
            }
            OutlinedButton(onClick = { typedText = "" }) {
                Text("Clear")
            }
        }
    }
}
