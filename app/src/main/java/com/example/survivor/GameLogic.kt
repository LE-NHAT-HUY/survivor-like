package com.example.survivor

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.*

data class LevelConfig(
    val id: Int,
    val name: String,
    val difficultyMultiplier: Float,
    val experienceTarget: Long,
    val targetTimeSeconds: Int,
    val backgroundColor: Color
)

class GameState(val config: LevelConfig) {
    var player by mutableStateOf(Player())
    val enemies = mutableStateListOf<Enemy>()
    val bullets = mutableStateListOf<Bullet>()
    val orbs = mutableStateListOf<ExperienceOrb>()
    val orbitals = mutableStateListOf<OrbitalBall>()
    
    var playState by mutableStateOf(GamePlayState.PLAYING)
    var isPaused by mutableStateOf(false)
    var frameTick by mutableLongStateOf(0L)
    
    var gameTime by mutableStateOf(0L) // milliseconds
    var screenSize by mutableStateOf(Size.Zero)
    var killCount by mutableStateOf(0)
    var isFacingLeft by mutableStateOf(false)

    var availableUpgrades by mutableStateOf<List<Upgrade>>(emptyList())

    val isGameOver: Boolean get() = playState == GamePlayState.GAME_OVER || playState == GamePlayState.GAME_WON
    val isWin: Boolean get() = playState == GamePlayState.GAME_WON
    val isLevelUpPending: Boolean get() = playState == GamePlayState.LEVEL_UP

    // --- LOGIC SẤM SÉT & THỨC TỈNH ---
    val lightningEffects = mutableStateListOf<LightningEffect>()
    var lightningLevel by mutableIntStateOf(0)
    var areaMultiplier by mutableStateOf(1f)
    var isLightningAwakened by mutableStateOf(false)
    
    var lastLightningTime = 0L
    var lightningCooldown = 2000L
    var lightningDamage = 30f

    // Vùng Bão Tố (Storm Zone)
    val baseStormZoneRadius = 200f
    val stormZoneRadius: Float get() = baseStormZoneRadius * areaMultiplier
    private val stormDamageInterval = 200L // 0.2 giây
    private var lastStormDamageTime = 0L
    
    private val waveManager = WaveManager(this)
    private var playerVelocity = Offset.Zero

    fun update(nanos: Long, joystickOffset: Offset) {
        if (isPaused || (playState != GamePlayState.PLAYING && playState != GamePlayState.BOSS_FIGHT)) return
        
        frameTick++
        val deltaMs = 16L
        gameTime += deltaMs

        updatePlayer(joystickOffset)
        if (screenSize != Size.Zero) {
            waveManager.update(gameTime, player.position, playerVelocity, screenSize)
        }
        updateEnemies()
        updateBullets()
        updateOrbs()
        updateOrbitals()
        updateLightning()
        
        if (player.hp <= 0) {
            playState = GamePlayState.GAME_OVER
        }
    }

    private fun updateLightning() {
        if (lightningLevel <= 0) return

        if (isLightningAwakened) {
            // Logic Thức tỉnh: Vùng Bão Tố
            if (gameTime - lastStormDamageTime > stormDamageInterval) {
                enemies.toList().forEach { enemy ->
                    if (enemy.position.distanceTo(player.position) < stormZoneRadius) {
                        enemy.hp -= lightningDamage * 0.5f
                        if (enemy.hp <= 0) onEnemyKilled(enemy)
                    }
                }
                lastStormDamageTime = gameTime
            }
        } else {
            // Logic Bình thường: Đánh tia sét ngẫu nhiên
            lightningEffects.removeAll { gameTime - it.createTime > it.durationMs }

            if (gameTime - lastLightningTime > lightningCooldown) {
                val targetsCount = 2 + lightningLevel
                val targets = enemies.asSequence()
                    .filter { it.position.distanceTo(player.position) < 800f }
                    .shuffled()
                    .take(targetsCount)
                    .toList()

                if (targets.isNotEmpty()) {
                    targets.forEach { enemy ->
                        enemy.hp -= lightningDamage
                        lightningEffects.add(LightningEffect(
                            targetPosition = enemy.position, 
                            createTime = gameTime,
                            radius = 20f * areaMultiplier
                        ))
                        if (enemy.hp <= 0) onEnemyKilled(enemy)
                    }
                    lastLightningTime = gameTime
                }
            }
        }
    }

    private fun updatePlayer(joystickOffset: Offset) {
        if (joystickOffset != Offset.Zero) {
            val angle = atan2(joystickOffset.y, joystickOffset.x)
            val moveX = cos(angle) * player.speed
            val moveY = sin(angle) * player.speed
            playerVelocity = Offset(moveX, moveY)
            player.position += playerVelocity
            player.isMoving = true
            isFacingLeft = joystickOffset.x < 0
        } else {
            playerVelocity = Offset.Zero
            player.isMoving = false
        }

        if (gameTime - player.lastFireTime > player.attackCooldownMs) {
            fireBullet()
            player.lastFireTime = gameTime
        }
    }

    private fun updateEnemies() {
        val enemiesToDespawn = mutableListOf<Enemy>()
        enemies.toList().forEach { enemy ->
            val vectorToPlayer = player.position - enemy.position
            val dist = vectorToPlayer.getDistance()

            if (dist > 0) {
                enemy.position += (vectorToPlayer / dist) * enemy.speed
            }

            if (dist < player.radius + enemy.radius) {
                if (gameTime - player.lastDamageTime >= 1000L) {
                    player.hp -= enemy.damage
                    player.lastDamageTime = gameTime
                }
            }

            if (dist > 2500f) {
                enemiesToDespawn.add(enemy)
            }
        }
        enemies.removeAll(enemiesToDespawn)
    }

    private fun updateBullets() {
        val bulletsToRemove = mutableListOf<Bullet>()
        bullets.toList().forEach { bullet ->
            bullet.position += bullet.velocity
            
            if (bullet.position.distanceTo(player.position) > 2000f) {
                bulletsToRemove.add(bullet)
            }

            enemies.toList().forEach { enemy ->
                if (bullet.position.distanceTo(enemy.position) < bullet.radius + enemy.radius) {
                    enemy.hp -= bullet.damage
                    bulletsToRemove.add(bullet)
                    
                    if (enemy.hp <= 0) {
                        onEnemyKilled(enemy)
                    }
                    return@forEach
                }
            }
        }
        bullets.removeAll(bulletsToRemove)
    }

    private fun updateOrbitals() {
        orbitals.forEach { orbital ->
            orbital.angle += orbital.speed
            val orbPos = player.position + Offset(cos(orbital.angle) * orbital.distance, sin(orbital.angle) * orbital.distance)
            
            enemies.toList().forEach { enemy ->
                if (enemy.position.distanceTo(orbPos) < orbital.radius + enemy.radius) {
                    enemy.hp -= orbital.damage
                    if (enemy.hp <= 0) {
                        onEnemyKilled(enemy)
                    }
                }
            }
        }
    }

    private fun onEnemyKilled(enemy: Enemy) {
        if (enemies.remove(enemy)) {
            orbs.add(ExperienceOrb(enemy.position, amount = enemy.exp.toFloat()))
            killCount++
            if (enemy.type is MonsterType.Treant) {
                playState = GamePlayState.GAME_WON
            }
        }
    }

    private fun fireBullet() {
        val target = enemies.minByOrNull { it.position.distanceTo(player.position) } ?: return
        val vectorToTarget = target.position - player.position
        val velocity = (vectorToTarget / vectorToTarget.getDistance()) * 20f
        bullets.add(Bullet(player.position, velocity, damage = player.damage))
    }

    private fun updateOrbs() {
        val orbsToRemove = mutableListOf<ExperienceOrb>()
        orbs.toList().forEach { orb ->
            if (player.position.distanceTo(orb.position) < player.radius + orb.radius) {
                player.exp += orb.amount
                if (player.exp >= player.nextLevelExp) {
                    triggerLevelUp()
                }
                orbsToRemove.add(orb)
            }
        }
        orbs.removeAll(orbsToRemove)
    }

    private fun triggerLevelUp() {
        player.level++
        player.exp -= player.nextLevelExp
        player.nextLevelExp *= 1.3f

        val allUpgrades = mutableListOf(
            Upgrade.SpeedBoost,
            Upgrade.FireRateBoost,
            Upgrade.OrbitalBallUnlock,
            Upgrade.AreaBoost
        )
        
        // Kiểm tra điều kiện thức tỉnh
        if (lightningLevel >= 5 && areaMultiplier >= 1.5f && !isLightningAwakened) {
            allUpgrades.add(Upgrade.LightningEvolution)
        } else if (lightningLevel < 5) {
            allUpgrades.add(Upgrade.LightningUpgrade)
        }

        availableUpgrades = allUpgrades.shuffled().take(3)
        playState = GamePlayState.LEVEL_UP
    }

    fun applyUpgrade(upgrade: Upgrade) {
        when (upgrade) {
            is Upgrade.SpeedBoost -> player.speed *= 1.2f
            is Upgrade.FireRateBoost -> player.attackCooldownMs = (player.attackCooldownMs * 0.85f).toLong()
            is Upgrade.OrbitalBallUnlock -> orbitals.add(OrbitalBall(initialAngle = orbitals.size * 2f))
            is Upgrade.AreaBoost -> areaMultiplier += 0.1f
            is Upgrade.LightningUpgrade -> {
                lightningLevel++
                lastLightningTime = gameTime
            }
            is Upgrade.LightningEvolution -> {
                isLightningAwakened = true
            }
        }
        playState = GamePlayState.PLAYING
    }
}

fun Offset.distanceTo(other: Offset): Float {
    return (this - other).getDistance()
}
