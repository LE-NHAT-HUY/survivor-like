package com.example.survivor

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import kotlin.math.*
import kotlin.random.Random

@Composable
fun GameScreen(
    levelConfig: LevelConfig,
    onGameOver: (Boolean, Int, Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val gameState = remember { GameState(levelConfig) }
    var joystickOffset by remember { mutableStateOf(Offset.Zero) }
    val llamaSpriteSheet = ImageBitmap.imageResource(id = R.drawable.skinwaker)
    val backgroundBitmap = ImageBitmap.imageResource(id = R.drawable.nen2)
    val backgroundBrush = remember(backgroundBitmap) { ShaderBrush(ImageShader(backgroundBitmap, TileMode.Repeated, TileMode.Repeated)) }

    LaunchedEffect(gameState.isGameOver, gameState.isPaused) {
        while (!gameState.isGameOver) {
            withFrameNanos { nanos -> gameState.update(nanos, joystickOffset) }
        }
        if (gameState.isGameOver) onGameOver(gameState.isWin, gameState.killCount, gameState.player.level)
    }

    Box(modifier = Modifier.fillMaxSize().background(levelConfig.backgroundColor).onSizeChanged { gameState.screenSize = it.toSize() }) {

        Canvas(modifier = Modifier.fillMaxSize()) {
            val tick = gameState.frameTick
            val screenWidth = size.width
            val screenHeight = size.height
            val cameraOffsetX = (screenWidth / 2) - gameState.player.position.x
            val cameraOffsetY = (screenHeight / 2) - gameState.player.position.y
            val playerCenter = Offset(screenWidth / 2, screenHeight / 2)

            withTransform({ scale(scaleX = 0.65f, scaleY = 0.65f, pivot = center) }) {
                translate(left = cameraOffsetX, top = cameraOffsetY) {
                    val bgWidth = screenWidth * 15f
                    val bgHeight = screenHeight * 15f
                    drawRect(brush = backgroundBrush, topLeft = Offset(gameState.player.position.x - bgWidth / 2, gameState.player.position.y - bgHeight / 2), size = Size(bgWidth, bgHeight))
                    
                    gameState.enemies.forEach { enemy -> 
                        drawRect(color = Color.Red, topLeft = enemy.position - Offset(enemy.radius, enemy.radius), size = Size(enemy.radius * 2, enemy.radius * 2)) 
                    }
                    
                    gameState.bullets.forEach { bullet -> 
                        drawCircle(color = Color.Yellow, radius = bullet.radius, center = bullet.position) 
                    }
                    
                    gameState.orbs.forEach { orb -> 
                        drawRect(color = Color.Green, topLeft = orb.position - Offset(orb.radius/2, orb.radius/2), size = Size(orb.radius, orb.radius)) 
                    }
                    
                    gameState.orbitals.forEach { orbital ->
                        val offsetX = cos(orbital.angle) * orbital.distance
                        val offsetY = sin(orbital.angle) * orbital.distance
                        drawCircle(color = Color(0xFFBB86FC), radius = orbital.radius, center = gameState.player.position + Offset(offsetX, offsetY))
                    }

                    // --- VẼ SẤM SÉT HOẶC BÃO TỐ ---
                    if (gameState.isLightningAwakened) {
                        // VẼ VÙNG BÃO TỐ (STORM ZONE)
                        val zoneRadius = gameState.stormZoneRadius
                        drawCircle(
                            color = Color.Cyan.copy(alpha = 0.15f),
                            radius = zoneRadius,
                            center = gameState.player.position
                        )
                        drawCircle(
                            color = Color.Cyan.copy(alpha = 0.3f),
                            radius = zoneRadius,
                            center = gameState.player.position,
                            style = Stroke(width = 4f * gameState.areaMultiplier)
                        )
                        
                        // Hiệu ứng tia điện nhỏ xung quanh viền
                        val random = Random(tick / 5)
                        repeat(8) {
                            val angle = random.nextFloat() * 2 * PI.toFloat()
                            val startDist = zoneRadius - 15f
                            val endDist = zoneRadius + 25f
                            val startX = gameState.player.position.x + cos(angle) * startDist
                            val startY = gameState.player.position.y + sin(angle) * startDist
                            val endX = gameState.player.position.x + cos(angle + (random.nextFloat() - 0.5f) * 0.3f) * endDist
                            val endY = gameState.player.position.y + sin(angle + (random.nextFloat() - 0.5f) * 0.3f) * endDist
                            
                            drawLine(
                                color = Color.White.copy(alpha = 0.8f),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 3f * gameState.areaMultiplier
                            )
                        }
                    } else {
                        // VẼ TIA SÉT BÌNH THƯỜNG
                        gameState.lightningEffects.forEach { effect ->
                            val elapsed = gameState.gameTime - effect.createTime
                            val progress = elapsed / effect.durationMs.toFloat()
                            val alpha = (1f - progress).coerceIn(0f, 1f)

                            if (alpha > 0) {
                                val startPoint = effect.targetPosition - Offset(0f, 1200f)
                                val segments = 8
                                val segmentHeight = 1200f / segments
                                
                                var currentPoint = startPoint
                                val random = Random(effect.createTime)

                                for (i in 1..segments) {
                                    val nextY = startPoint.y + (i * segmentHeight)
                                    val offsetX = if (i == segments) 0f else (random.nextFloat() - 0.5f) * 150f
                                    val nextPoint = Offset(startPoint.x + offsetX, nextY)

                                    drawLine(
                                        color = Color.Cyan.copy(alpha = alpha * 0.5f),
                                        start = currentPoint,
                                        end = nextPoint,
                                        strokeWidth = 20f * alpha * gameState.areaMultiplier,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.White.copy(alpha = alpha),
                                        start = currentPoint,
                                        end = nextPoint,
                                        strokeWidth = 6f * alpha * gameState.areaMultiplier,
                                        cap = StrokeCap.Round
                                    )
                                    currentPoint = nextPoint
                                }

                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = effect.radius * 2f * alpha,
                                    center = effect.targetPosition
                                )
                                drawCircle(
                                    color = Color.Cyan.copy(alpha = alpha * 0.4f),
                                    radius = effect.radius * 3.5f * alpha,
                                    center = effect.targetPosition
                                )
                            }
                        }
                    }
                }

                // --- VẼ NHÂN VẬT (Bên trong camera scale) ---
                val player = gameState.player
                val totalFrames = 6
                val animationSpeed = 8
                val currentFrame = if (player.isMoving) (tick / animationSpeed % totalFrames).toInt() else 0
                val frameWidth = llamaSpriteSheet.width / 2
                val frameHeight = llamaSpriteSheet.height / 3
                val col = currentFrame % 2
                val row = currentFrame / 2
                val srcSize = IntSize(frameWidth, frameHeight)
                val dstWidth = player.radius * 3f
                val dstHeight = (dstWidth * frameHeight) / frameWidth
                val dstSize = IntSize(dstWidth.toInt(), dstHeight.toInt())
                val topLeft = IntOffset((playerCenter.x - dstSize.width / 2).toInt(), (playerCenter.y - dstSize.height / 2).toInt())

                withTransform({
                    scale(scaleX = 0.8f, scaleY = 0.8f, pivot = playerCenter)
                    if (gameState.isFacingLeft) scale(scaleX = -1f, scaleY = 1f, pivot = playerCenter)
                }) {
                    drawImage(image = llamaSpriteSheet, srcOffset = IntOffset(col * frameWidth, row * frameHeight), srcSize = srcSize, dstOffset = topLeft, dstSize = dstSize)
                }

                // --- THANH MÁU (Bên trong camera scale) ---
                val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)
                val barWidth = 60f
                val barHeight = 8f
                val barX = playerCenter.x - (barWidth / 2)
                val barY = playerCenter.y + 45f

                drawRoundRect(color = Color.Black, topLeft = Offset(barX, barY), size = Size(barWidth, barHeight), cornerRadius = CornerRadius(4f, 4f))
                drawRoundRect(color = Color.Red, topLeft = Offset(barX, barY), size = Size(barWidth * hpRatio, barHeight), cornerRadius = CornerRadius(4f, 4f))
                drawRoundRect(color = Color.White, topLeft = Offset(barX, barY), size = Size(barWidth, barHeight), cornerRadius = CornerRadius(4f, 4f), style = Stroke(width = 1f))
            }
        }

        GameHUD(gameState = gameState, onBackToMenu = onNavigateBack)
        Joystick(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp), onMove = { offset -> joystickOffset = offset })
        if (gameState.isLevelUpPending) LevelUpDialog(gameState)
    }
}

@Composable
fun GameHUD(gameState: GameState, onBackToMenu: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        val expProgress = (gameState.player.exp / gameState.player.nextLevelExp).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = expProgress,
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(10.dp),
            color = Color.Cyan,
            trackColor = Color.DarkGray
        )

        Box(modifier = Modifier.fillMaxSize().padding(top = 16.dp, start = 16.dp, end = 16.dp)) {
            Column(modifier = Modifier.align(Alignment.TopStart), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp)).border(1.dp, Color.Gray, RoundedCornerShape(8.dp)).padding(4.dp)
                ) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.DarkGray), contentAlignment = Alignment.Center) { Text("👤", fontSize = 20.sp) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Lv.${gameState.player.level}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(end = 8.dp))
                }
                val minutes = (gameState.gameTime / 1000) / 60
                val seconds = (gameState.gameTime / 1000) % 60
                Text(text = String.format("%02d:%02d", minutes, seconds), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            IconButton(
                onClick = { gameState.isPaused = true },
                modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
        }

        if (gameState.isPaused) PauseMenu(onContinue = { gameState.isPaused = false }, onExit = onBackToMenu)
    }
}

@Composable
fun PauseMenu(onContinue: () -> Unit, onExit: () -> Unit) {
    Dialog(onDismissRequest = onContinue) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("TẠM DỪNG", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Yellow)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                    Text("TIẾP TỤC", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Color.Red), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
                    Text("TRỞ VỀ TRANG CHỦ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun Joystick(modifier: Modifier, onMove: (Offset) -> Unit) {
    var thumbOffset by remember { mutableStateOf(Offset.Zero) }
    val radius = 100f
    Box(
        modifier = modifier.size(100.dp).pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = { thumbOffset = Offset.Zero; onMove(Offset.Zero) },
                onDrag = { _, dragAmount ->
                    val newOffset = thumbOffset + dragAmount
                    val distance = sqrt(newOffset.x * newOffset.x + newOffset.y * newOffset.y)
                    thumbOffset = if (distance <= radius) newOffset else Offset((newOffset.x / distance) * radius, (newOffset.y / distance) * radius)
                    onMove(thumbOffset)
                }
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.2f), radius = radius)
            drawCircle(Color.White, radius = radius, style = Stroke(width = 2f))
            drawCircle(Color.White.copy(alpha = 0.5f), radius = 40f, center = center + thumbOffset)
        }
    }
}

@Composable
fun LevelUpDialog(gameState: GameState) {
    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LEVEL UP!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Yellow)
                Spacer(Modifier.height(16.dp))
                gameState.availableUpgrades.forEach { upgrade ->
                    Button(onClick = { gameState.applyUpgrade(upgrade) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) {
                        Column {
                            Text(upgrade.title, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(upgrade.description, fontSize = 12.sp, color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}
