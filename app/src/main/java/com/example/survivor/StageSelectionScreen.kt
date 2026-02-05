package com.example.survivor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- DATA CLASS ---
data class Stage(
    val id: Int,
    val name: String,
    val desc: String,
    val isLocked: Boolean,
    val requiredLevel: Int,
    val staminaCost: Int
)

// --- Màn hình chính (Đã bỏ Dialog) ---
@Composable
fun StageSelectionScreen(
    stages: List<Stage>,
    onStageSelected: (Stage) -> Unit,
    onBack: () -> Unit
) {
    val darkBackgroundColor = Color(0xFF0F0F0F)
    var selectedTab by remember { mutableStateOf("Tất cả") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = darkBackgroundColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- 1. HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Lựa chọn bản đồ",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // --- 2. DANH SÁCH MÀN CHƠI ---
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                items(stages) { stage ->
                    StageCard(
                        stage = stage,
                        onEnterClick = { onStageSelected(stage) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // --- 3. FOOTER TABS ---
            StageCategoryTabs(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}

// --- CARD CHO MỖI MÀN CHƠI ---
@Composable
fun StageCard(
    stage: Stage,
    onEnterClick: () -> Unit
) {
    val cardColor = Color(0xFF1E1E1E)
    val borderColor = Color.Gray.copy(alpha = 0.3f)

    Box {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .alpha(if (stage.isLocked) 0.5f else 1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stage.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stage.desc, fontSize = 14.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color.DarkGray, RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Red.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                         Text("BOSS", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }

                Divider(color = borderColor, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DifficultyButton("Thường", isSelected = true)
                        DifficultyButton("Khó", isSelected = false)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = onEnterClick,
                        enabled = !stage.isLocked,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB22222),
                            disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Thể lực",
                            tint = Color.Yellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${stage.staminaCost}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("NHẬP", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        if (stage.isLocked) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Khóa",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Yêu cầu cấp ${stage.requiredLevel}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DifficultyButton(text: String, isSelected: Boolean, enabled: Boolean = true) {
    val selectedColor = Color.Red.copy(alpha = 0.8f)
    val defaultColor = Color.Gray.copy(alpha = 0.2f)
    Surface(
        onClick = { },
        enabled = enabled,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, if (isSelected) selectedColor else Color.Transparent),
        color = if (isSelected) selectedColor.copy(alpha = 0.1f) else defaultColor,
        modifier = Modifier.sizeIn(minWidth = 60.dp, minHeight = 32.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(text, fontSize = 12.sp, color = if (enabled) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StageCategoryTabs(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf("Tất cả", "Xếp hạng", "Trang trại", "Địa ngục")
    val selectedBorderColor = Color.Yellow

    Column {
        Divider(color = Color.Gray.copy(alpha = 0.2f), thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tabName ->
                val isSelected = selectedTab == tabName
                TextButton(
                    onClick = { onTabSelected(tabName) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tabName,
                        color = if (isSelected) selectedBorderColor else Color.Gray,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
