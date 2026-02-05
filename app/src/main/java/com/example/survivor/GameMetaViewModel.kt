package com.example.survivor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class GameMetaViewModel : ViewModel() {
    var gold by mutableStateOf(1000)
    var gems by mutableStateOf(50)
    var stamina by mutableStateOf(20)
    var maxStamina by mutableStateOf(20)
    
    // Mock data for Heroes/Equipment
    var selectedHero by mutableStateOf("main")
    
    fun addGold(amount: Int) {
        gold += amount
    }

    fun spendStamina(amount: Int): Boolean {
        if (stamina >= amount) {
            stamina -= amount
            return true
        }
        return false
    }
}
