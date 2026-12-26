package moe.pxe.macecompanion.stateManagers

import moe.pxe.macecompanion.enums.achievements.AchievementResetConditions
import moe.pxe.macecompanion.stateManagers.AchievementManager.clearTriggersForResetCondition
import moe.pxe.macecompanion.stateManagers.AchievementManager.updateAllAchievements
import moe.pxe.macecompanion.stateManagers.EliminationManager.eliminated
import moe.pxe.macecompanion.stateManagers.RoundManager.round
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items

object AccuracyManager {
    var maceAttempts = mutableMapOf<Int, Boolean>()
    var hasMace: Boolean = false
    var hadMaceLastTick: Boolean = false
    var hasWindCharge: Boolean = false
    var lastRoundWithMace: Int = -1

    fun resetAccuracyData(){
        maceAttempts = mutableMapOf()
        hasMace = false
        lastRoundWithMace = -1
    }

    fun hasValidItem(item: Item): Boolean {
        if(eliminated) return false;
        val client: Minecraft = Minecraft.getInstance()
        val player: LocalPlayer = Minecraft.getInstance().player ?: return false
        val xp: Float = player.experienceProgress
        if(xp < 0.1f) return false
        val screen: Screen? = client.gui.screen()
        val isScreenOpen: Boolean = screen != null && screen is AbstractContainerScreen<*>
        if(isScreenOpen) return false;
        return player.inventory.hasAnyOf(setOf(item))
    }

    fun registerAccuracyListeners(){
        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick { _ ->
            hasMace = hasValidItem(Items.MACE)
            hasWindCharge = hasValidItem(Items.WIND_CHARGE)
            if (hasMace) {
                lastRoundWithMace = round
                if (!(maceAttempts[round] ?: false) && !hasWindCharge) maceAttempts[round] = false
                if(!hadMaceLastTick) clearTriggersForResetCondition(AchievementResetConditions.MACE)
            }
            if(hasMace != hadMaceLastTick){
                updateAllAchievements()
                hadMaceLastTick = hasMace
            }
        })
    }
}