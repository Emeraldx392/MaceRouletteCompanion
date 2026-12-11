package moe.pxe.macecompanion.stateManagers

import moe.pxe.macecompanion.CustomToasts.sendChaosDustToast
import moe.pxe.macecompanion.CustomToasts.sendEternalElectorToast
import moe.pxe.macecompanion.CustomToasts.sendModifierChargerToast
import moe.pxe.macecompanion.MaceCompanion.Companion.DEBUG_MODE
import moe.pxe.macecompanion.stateManagers.ModifierManager.getModifierFromMessage
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import java.util.concurrent.CompletableFuture

object ConsumableManager {
    var eternalElectorPlayer: String? = null
    var eternalElectorModifier: String? = null

    val modifierChargerRegex = Regex("""⏵ (.+) used a Modifier Charger on (.+)!\n.+◇ It will be charged for its next (\d+) appearances!""")
    val chaosDustChaosRegex = Regex("""⏵ (.+) activated Chaos!\n\s+◇ The next round will have five modifiers!""")
    val chaosDustMayhemRegex = Regex("""⏵ (.+) activated Mayhem!\n\s+◇ The next round will have seven modifiers!""")
    val chaosDustDoomsdayRegex = Regex("""⏵ (.+) activated Doomsday!\n\s+◇ The next round will have ten modifiers!""")
    val eternalElectorRegex = Regex("""⏵ (.+) used a Eternal Elector for (.+)!""")
    val eternalElectorPositionRegex = Regex("""◇ It has been queued at position #(\d+)!""")

    fun resetConsumableData(){
        eternalElectorModifier = null
        eternalElectorPlayer = null
    }

    fun registerConsumableListeners() {
        ClientReceiveMessageEvents.GAME.register { message, overlay ->
            val text = message.string.trim()

            if (overlay) return@register
            if (!text.startsWith("⏵") && !text.contains("#")) return@register
            if (!PlotManager.onMaceRoulette && !DEBUG_MODE) return@register

            CompletableFuture.runAsync {
            modifierChargerRegex.matchEntire(text)?.groups?.let {
                val player = it[1]?.value.toString()
                val modifier = getModifierFromMessage(message)
                val appearences = it[3]?.value?.toIntOrNull() ?: 0
                sendModifierChargerToast(modifier, appearences, player)
            }
            chaosDustChaosRegex.matchEntire(text)?.groups?.let {
                val player = it[1]?.value.toString()
                sendChaosDustToast(player, "Chaos")
            }
            chaosDustMayhemRegex.matchEntire(text)?.groups?.let {
                val player = it[1]?.value.toString()
                sendChaosDustToast(player, "Mayhem")
            }
            chaosDustDoomsdayRegex.matchEntire(text)?.groups?.let {
                val player = it[1]?.value.toString()
                sendChaosDustToast(player, "Doomsday")
            }
            eternalElectorRegex.matchEntire(text)?.groups?.let {
                eternalElectorPlayer = it[1]?.value.toString()
                eternalElectorModifier = getModifierFromMessage(message).getTranslatable().string
            }
            eternalElectorPositionRegex.matchEntire(text)?.groups?.let {
                val queuePosition = it[1]?.value!!.toInt()
                if (eternalElectorPlayer != null && eternalElectorModifier != null) sendEternalElectorToast(eternalElectorModifier, eternalElectorPlayer, queuePosition)
                eternalElectorPlayer = null
                eternalElectorModifier = null
            }
        }
            return@register
        }
    }
}