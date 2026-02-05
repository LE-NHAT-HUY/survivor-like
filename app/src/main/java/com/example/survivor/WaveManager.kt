package com.example.survivor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.*
import kotlin.random.Random

class WaveManager(private val gameState: GameState) {
    private val MAX_ENEMIES_ON_SCREEN = 500
    private var lastSlimeSpawnTime = 0L
    private var lastWolfSpawnTime = 0L
    
    private var bossSpawned = false

    fun update(gameTimeMs: Long, playerPosition: Offset, playerVelocity: Offset, screenSize: Size) {
        val gameTimeSeconds = (gameTimeMs / 1000).toInt()
        
        // Handle Boss spawn at 5:00 (300 seconds)
        if (gameTimeSeconds >= 300 && !bossSpawned) {
            spawnTreant(playerPosition, screenSize)
            bossSpawned = true
            return // Stop spawning other mobs when boss is here
        }

        // Only spawn mobs if boss hasn't spawned
        if (!bossSpawned) {
            updateSpawner(gameTimeSeconds, gameTimeMs, playerPosition, playerVelocity, screenSize)
        }
    }

    private fun updateSpawner(seconds: Int, currentTimeMs: Long, playerPos: Offset, playerVel: Offset, screenSize: Size) {
        when {
            // Giai đoạn 1 (0:00 - 0:30): Chỉ Slime, 1 con/2s
            seconds <= 30 -> {
                if (currentTimeMs - lastSlimeSpawnTime >= 2000L) {
                    spawnMonster(MonsterType.Slime, playerPos, playerVel, screenSize)
                    lastSlimeSpawnTime = currentTimeMs
                }
            }
            // Giai đoạn 2 (0:31 - 2:00): Slime (2 con/s), Wolf (1 con/3s)
            seconds <= 120 -> {
                // Slime: 2 con/s -> 500ms per spawn
                if (currentTimeMs - lastSlimeSpawnTime >= 500L) {
                    spawnMonster(MonsterType.Slime, playerPos, playerVel, screenSize)
                    lastSlimeSpawnTime = currentTimeMs
                }
                // Wolf: 1 con/3s -> 3000ms per spawn
                if (currentTimeMs - lastWolfSpawnTime >= 3000L) {
                    spawnMonster(MonsterType.Wolf, playerPos, playerVel, screenSize)
                    lastWolfSpawnTime = currentTimeMs
                }
            }
            // Giai đoạn 3 (2:01 - 5:00): Tổng 5 quái/s (Wolf xuất hiện nhiều hơn)
            seconds < 300 -> {
                // Mix: Wolf (3 con/s), Slime (2 con/s) -> Tổng 5/s
                if (currentTimeMs - lastWolfSpawnTime >= 333L) {
                    spawnMonster(MonsterType.Wolf, playerPos, playerVel, screenSize)
                    lastWolfSpawnTime = currentTimeMs
                }
                if (currentTimeMs - lastSlimeSpawnTime >= 500L) {
                    spawnMonster(MonsterType.Slime, playerPos, playerVel, screenSize)
                    lastSlimeSpawnTime = currentTimeMs
                }
            }
        }
    }

    private fun spawnMonster(type: MonsterType, playerPos: Offset, playerVelocity: Offset, screenSize: Size) {
        if (gameState.enemies.size >= MAX_ENEMIES_ON_SCREEN) return

        val radius = max(screenSize.width, screenSize.height) * 0.8f // Outside screen
        var angle = Random.nextFloat() * 2 * PI.toFloat()

        // Prediction for spawning in front of player
        if (Random.nextFloat() < 0.3f && playerVelocity != Offset.Zero) {
            val moveAngle = atan2(playerVelocity.y, playerVelocity.x)
            angle = moveAngle + (Random.nextFloat() - 0.5f) * (PI.toFloat() / 3f)
        }

        val spawnPos = playerPos + Offset(cos(angle) * radius, sin(angle) * radius)
        gameState.enemies.add(Enemy(initialPosition = spawnPos, type = type))
    }

    private fun spawnTreant(playerPos: Offset, screenSize: Size) {
        // Clear small mobs to focus on Boss
        gameState.enemies.clear()
        
        val spawnPos = playerPos + Offset(0f, -500f) // Spawn above player
        gameState.enemies.add(Enemy(initialPosition = spawnPos, type = MonsterType.Treant))
        
        // Transition game state if needed
        gameState.playState = GamePlayState.BOSS_FIGHT
    }
}
