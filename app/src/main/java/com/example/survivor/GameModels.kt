package com.example.survivor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.math.sqrt

// Define base stats for better balancing
const val PLAYER_BASE_SPEED = 5f

// New MonsterType sealed class
sealed class MonsterType(
    val hp: Float,
    val speed: Float,
    val exp: Int,
    val damage: Float, // Added damage for monsters
    val radius: Float = 30f
) {
    object Slime : MonsterType(hp = 10f, speed = 2f, exp = 1, damage = 5f) // Very slow
    object Wolf : MonsterType(hp = 25f, speed = PLAYER_BASE_SPEED * 1.05f, exp = 5, damage = 10f) // Sói rừng nâu, 5% faster than player
    object Treant : MonsterType(hp = 150f, speed = 1.5f, exp = 20, damage = 25f, radius = 60f) // Very slow, high damage, larger
}


enum class GamePlayState {
    PLAYING, BOSS_FIGHT, LEVEL_UP, GAME_OVER, GAME_WON
}

class Player(
    initialPosition: Offset = Offset(500f, 1000f),
    // Applying new base stats from the request
    initialHp: Float = 100f,
    initialMaxHp: Float = 100f,
    initialSpeed: Float = PLAYER_BASE_SPEED,
    initialAttackCooldownMs: Long = 1500L, // Renamed for clarity, 1.5 seconds
    initialDamage: Float = 10f, // Base attack damage
    initialExp: Float = 0f,
    initialNextLevelExp: Float = 3f,
    initialLevel: Int = 1,
    val radius: Float = 40f
) {
    var position by mutableStateOf(initialPosition)
    var hp by mutableStateOf(initialHp)
    var maxHp by mutableStateOf(initialMaxHp)
    var speed by mutableStateOf(initialSpeed)
    var attackCooldownMs by mutableStateOf(initialAttackCooldownMs)
    var damage by mutableStateOf(initialDamage)
    var lastFireTime by mutableStateOf(0L)
    var exp by mutableStateOf(initialExp)
    var nextLevelExp by mutableStateOf(initialNextLevelExp)
    var level by mutableStateOf(initialLevel)
    var isMoving by mutableStateOf(false)
    var facingLeft by mutableStateOf(true)
    var lastDamageTime by mutableStateOf(0L)
}

class Enemy(
    initialPosition: Offset,
    val type: MonsterType // Use the new sealed class
) {
    var position by mutableStateOf(initialPosition)
    var hp by mutableStateOf(type.hp)
    val maxHp by mutableStateOf(type.hp)
    val speed by mutableStateOf(type.speed)
    val radius by mutableStateOf(type.radius)
    val exp by mutableStateOf(type.exp)
    val damage by mutableStateOf(type.damage)
}

class Bullet(
    initialPosition: Offset,
    val velocity: Offset,
    val damage: Float, // Damage is now passed from the player
    val radius: Float = 10f
) {
    var position by mutableStateOf(initialPosition)
}

class ExperienceOrb(
    initialPosition: Offset,
    val amount: Float, // Amount can vary based on monster
    val radius: Float = 15f
) {
    var position by mutableStateOf(initialPosition)
}

class OrbitalBall(
    initialAngle: Float = 0f,
    val distance: Float = 150f,
    val radius: Float = 20f,
    val speed: Float = 0.05f,
    val damage: Float = 5f
) {
    var angle by mutableStateOf(initialAngle)
}

sealed class Upgrade(val title: String, val description: String) {
    object SpeedBoost : Upgrade("Tăng tốc độ", "Tăng 20% tốc độ di chuyển")
    object FireRateBoost : Upgrade("Tăng tốc bắn", "Giảm 15% thời gian nạp đạn")
    object OrbitalBallUnlock : Upgrade("Quả cầu ma thuật", "Triệu hồi quả cầu xoay quanh bảo vệ bạn")

    object LightningUpgrade : Upgrade("Sấm sét", "Triệu hồi sấm sét đánh quái. Cấp 5 sẽ thức tỉnh Bão Tố!")
    object AreaBoost : Upgrade("Bộ Khuếch Đại", "Tăng 10% phạm vi chiêu thức")
    object LightningEvolution : Upgrade("THỨC TỈNH: BÃO TỐ", "Biến sấm sét thành vùng bão tố vĩnh cửu quanh người!")
}

class LightningEffect(
    val targetPosition: Offset, // Vị trí tia sét đánh xuống (đầu quái)
    val createTime: Long,       // Thời điểm xuất hiện
    val durationMs: Long = 500L, // Tăng thời gian hiển thị lên 0.5s để dễ quan sát
    val radius: Float = 20f
)
