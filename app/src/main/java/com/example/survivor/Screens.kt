package com.example.survivor

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var text by remember { mutableStateOf("Liberal Dust") }
    var color by remember { mutableStateOf(Color.White) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        delay(1000)
        text = "HÀNH LANG"
        color = Color.Red
        
        val duration = 2000L
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < duration) {
            progress = (System.currentTimeMillis() - startTime).toFloat() / duration
            delay(16)
        }
        progress = 1f
        delay(500)
        onTimeout()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(32.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.width(200.dp).height(4.dp).clip(CircleShape),
                color = color,
                trackColor = Color.DarkGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageSelectionScreen(
    stages: List<LevelConfig>,
    onStageSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CHỌN CHƯƠNG") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            items(stages) { stage ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    onClick = { onStageSelected(stage.id) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(60.dp).background(stage.backgroundColor, RoundedCornerShape(8.dp)))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(stage.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Thời gian: ${stage.targetTimeSeconds / 60}:00", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    isWin: Boolean,
    kills: Int,
    gold: Int,
    level: Int,
    onConfirm: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isWin) "VICTORY" else "DEFEAT",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isWin) Color.Yellow else Color.Red
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                ResultRow("Quái tiêu diệt", kills.toString())
                ResultRow("Cấp độ đạt được", level.toString())
                ResultRow("Vàng nhận được", "+$gold")
                
                Spacer(modifier = Modifier.height(48.dp))
                
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("XÁC NHẬN", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 16.sp)
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
