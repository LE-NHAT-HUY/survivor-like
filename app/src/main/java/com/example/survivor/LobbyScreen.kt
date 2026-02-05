package com.example.survivor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun LobbyScreenPreview() {
    LobbyScreen(
        viewModel = GameMetaViewModel(),
        onStartClick = {}
    )
}

@Composable
fun LobbyScreen(viewModel: GameMetaViewModel, onStartClick: (Int) -> Unit) {
    var showStageSelection by remember { mutableStateOf(false) }

    val sampleStages = listOf(
        Stage(1, "Rừng Hắc Ám", "Quái vật cơ bản, dễ đối phó.", isLocked = false, requiredLevel = 1, staminaCost = 1),
        Stage(2, "Hầm Mộ Cổ", "Cạm bẫy và xác sống ở khắp nơi.", isLocked = false, requiredLevel = 5, staminaCost = 1),
        Stage(3, "Đầm Lầy Độc", "Môi trường độc hại, kẻ địch khó chịu.", isLocked = true, requiredLevel = 10, staminaCost = 2),
        Stage(4, "Pháo Đài Dung Nham", "Nóng bỏng và đầy rẫy quỷ dữ.", isLocked = true, requiredLevel = 20, staminaCost = 3)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
    ) {
        // --- NỀN VÀ HIỆU ỨNG ---
        Image(
            painter = painterResource(id = R.drawable.anhnen),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 1f
        )
        
        // Spotlight màu đỏ dưới chân nhân vật
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 80.dp)
                .size(250.dp, 100.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Red.copy(alpha = 0.6f), Color.Transparent),
                    )
                )
        )

        // --- GIAO DIỆN CHÍNH ---
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar(viewModel)
            
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                SideButtons()
                
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CharacterArea(viewModel)
                }
            }

            GameStartButton(onClick = { showStageSelection = true })
            Spacer(modifier = Modifier.height(60.dp))
            BottomNavBar()
        }

        if (showStageSelection) {
            StageSelectionScreen(
                stages = sampleStages,
                onStageSelected = { stage ->
                    showStageSelection = false
                    onStartClick(stage.id)
                },
                onBack = { showStageSelection = false }
            )
        }
    }
}

@Composable
fun TopBar(viewModel: GameMetaViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Player ID (Góc trên bên trái)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Diamond, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "PLAYER_ID",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                letterSpacing = 1.sp
            )
        }

        // Currencies & Menu (Góc trên bên phải)
        Row(verticalAlignment = Alignment.Top) {
            Column(
                horizontalAlignment = Alignment.End,
                // THÊM MODIFIER NÀY VÀO ĐỂ THU NHỎ
                modifier = Modifier.graphicsLayer {
                    scaleX = 0.8f // Thu nhỏ chiều ngang còn 80%
                    scaleY = 0.8f // Thu nhỏ chiều dọc còn 80%
                    transformOrigin = TransformOrigin(1f, 0f) // QUAN TRỌNG: Neo dính vào góc Trên(0) - Phải(1)
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Cột Năng lượng (Lửa)
                    CurrencyBox(
                        icon = Icons.Default.LocalFireDepartment,
                        value = "${viewModel.stamina}/${viewModel.maxStamina}",
                        subValue = "17:43",
                        iconColor = Color(0xFFFFA500)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Cột Kim cương đỏ
                    CurrencyBox(
                        icon = Icons.Default.Favorite,
                        value = viewModel.gold.toString(),
                        showAdd = true,
                        iconColor = Color.Red
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Cột Kim cương xanh
                CurrencyBox(
                    icon = Icons.Filled.Diamond,
                    value = viewModel.gems.toString(),
                    showAdd = true,
                    iconColor = Color.Cyan
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            // Menu Icon
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
        }
    }
}

@Composable
fun CurrencyBox(icon: ImageVector, value: String, subValue: String? = null, showAdd: Boolean = false, iconColor: Color) {
    Row(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
            .border(1.dp, Color.DarkGray, RoundedCornerShape(2.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (subValue != null) {
                Text(text = subValue, color = Color.Gray, fontSize = 10.sp)
            }
        }
        if (showAdd) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
fun CharacterArea(viewModel: GameMetaViewModel) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowBackIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.llama_main),
                contentDescription = null,
                modifier = Modifier.size(280.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // Thanh kinh nghiệm (Giả lập)
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(18.dp)
                    .background(Color.Black, RoundedCornerShape(2.dp))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.34f)
                        .fillMaxHeight()
                        .background(Color.Gray)
                )
                Text(
                    text = "119/350",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(text = viewModel.selectedHero, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                        .border(1.dp, Color.Gray, RoundedCornerShape(2.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Thông tin anh hùng", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                        .border(1.dp, Color.Gray, RoundedCornerShape(2.dp))
                        .padding(4.dp)
                ) {
                    Icon(Icons.Default.GridView, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun SideButtons() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SideIconItem("Sự hiện diện", Icons.Default.Event, hasNotification = true)
            Spacer(modifier = Modifier.height(20.dp))
            SideIconItem("Nhiệm vụ", Icons.Default.Assignment)
        }
        
        Column(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SideIconItem("Xóa QC", Icons.Default.Block, isPremium = true)
            Spacer(modifier = Modifier.height(20.dp))
            SideIconItem("Phần thưởng", Icons.Default.Redeem)
        }
    }
}

@Composable
fun SideIconItem(label: String, icon: ImageVector, hasNotification: Boolean = false, isPremium: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp).offset(y = (-170).dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(45.dp))
            if (hasNotification) {
                Box(modifier = Modifier.size(8.dp).background(Color.Red, CircleShape).align(Alignment.TopEnd).offset(x = (-4).dp, y = 4.dp))
            }
            if (isPremium) {
                Text("AD", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopEnd))
            }
        }
        Text(text = label, color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center, lineHeight = 12.sp)
    }
}

@Composable
fun GameStartButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(280.dp)
            .height(80.dp)
            .border(2.dp, Color.DarkGray, RoundedCornerShape(4.dp))
            .padding(4.dp)
            .border(1.dp, Color.Gray, RoundedCornerShape(2.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Bắt đầu trò chơi",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
@Composable
fun BottomNavBar() {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        // Phần hiển thị "Mời bạn bè" (Giữ nguyên)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-16).dp, y = (-40).dp)
                .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                .border(1.dp, Color.Gray, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Diamond, contentDescription = null, tint = Color.Cyan, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Mời bạn bè", color = Color.White, fontSize = 12.sp)
        }

        // Phần Thanh Menu dưới cùng (Đã cập nhật Icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color(0xFF111111)),
            verticalAlignment = Alignment.Bottom
        ) {
            // 1. Vật phẩm (Giữ nguyên)
            BottomTabItem(
                label = "Vật phẩm",
                icon = painterResource(id = R.drawable.iconbalo_removebg),
                modifier = Modifier.weight(1f)
            )

            // 2. Năng lực (Thay Icon Lock -> icon_kinang)
            BottomTabItem(
                label = "Năng lực",
                icon = painterResource(id = R.drawable.icon_kinang), // Đã thay đổi
                isLocked = true, // Giữ lại trạng thái khóa nếu bạn muốn
                modifier = Modifier.weight(1f)
            )

            // 3. Trò chơi (Thay Icon Shield -> icon_batdau)
            BottomTabItem(
                label = "Trò chơi",
                icon = painterResource(id = R.drawable.icon_batdau), // Đã thay đổi
                isMain = true,
                modifier = Modifier.weight(1.2f)
            )

            // 4. Cửa hàng (Thay Icon Store -> icon_cuahang)
            BottomTabItem(
                label = "Cửa hàng",
                icon = painterResource(id = R.drawable.icon_cuahang), // Đã thay đổi
                hasNotification = true,
                modifier = Modifier.weight(1f)
            )

            // 5. Nhiệm vụ (Thay Icon AssignmentInd -> icon_nhiemvu)
            BottomTabItem(
                label = "Nhiệm vụ",
                icon = painterResource(id = R.drawable.icon_nhiemvu), // Đã thay đổi
                isLocked = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun BottomTabItem(
    label: String,
    icon: Any,
    isLocked: Boolean = false,
    isMain: Boolean = false,
    hasNotification: Boolean = false,
    modifier: Modifier
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        val boxWidth = if (isMain) 82.dp else 73.dp
        val boxHeight = if (isMain) 82.dp else 73.dp

        Box(
            modifier = Modifier.size(width = boxWidth, height = boxHeight),
            contentAlignment = Alignment.Center
        ) {
            // A. ẢNH NỀN KHUNG
            Image(
                painter = painterResource(id = R.drawable.khung_icon),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                // B. ICON
                val iconSize = if (isMain) 58.dp else 48.dp

                when (icon) {
                    is ImageVector -> {
                        // Với Vector Icon (đơn sắc), đổi màu tint là cách tốt nhất
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isLocked) Color.Gray else Color.White,
                            modifier = Modifier.size(iconSize)
                        )
                    }
                    is Painter -> {
                        // --- SỬA Ở ĐÂY CHO ẢNH MÀU (Năng lực, Nhiệm vụ) ---
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            // 1. Luôn giữ màu gốc của ảnh (Không tô xám)
                            tint = Color.Unspecified,
                            modifier = Modifier
                                .size(iconSize)
                                // 2. Làm tối bằng cách giảm độ trong suốt (Alpha)
                                // 0.5f nghĩa là mờ đi 50% -> Trông sẽ tối hơn trên nền đen
                                .alpha(if (isLocked) 0.5f else 1f)
                        )
                    }
                }

                // C. CHỮ
                Text(
                    text = label,
                    // Chữ cũng nên tối đi chút nếu bị khóa
                    color = if (isLocked) Color.Gray else Color.LightGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y = (-2).dp)
                )
            }

            // D. BIỂU TƯỢNG Ổ KHÓA (LOCK)
            if (isLocked) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.Gray, // Màu xám nhạt cho ổ khóa
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                )
            }

            // E. CHẤM ĐỎ THÔNG BÁO
            if (hasNotification) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color.Red, CircleShape)
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = 4.dp)
                )
            }
        }
    }
}
