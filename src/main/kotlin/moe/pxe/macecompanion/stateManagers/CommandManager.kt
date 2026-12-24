package moe.pxe.macecompanion.stateManagers

import com.google.common.base.CharMatcher
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import moe.pxe.macecompanion.CustomToasts
import moe.pxe.macecompanion.MaceCompanion.Companion.DEBUG_MODE
import moe.pxe.macecompanion.dataClasses.ModifierInstance
import moe.pxe.macecompanion.resourceLoaders.EventResourceLoader
import moe.pxe.macecompanion.resourceLoaders.ModifierResourceLoader
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.commands.arguments.BooleanArgument
import net.minecraft.commands.arguments.IntegerArgument
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors
import java.util.concurrent.CompletableFuture

object CommandManager {
    val client = Minecraft.getInstance()

    val MATCH_SPLITTER: CharMatcher = CharMatcher.anyOf("._/");

    private fun matchesSubStr(pattern: String, input: String): Boolean {
        var index: Int = 0;
        while (!input.startsWith(pattern, index)) {
            val indexOfSplitter: Int = MATCH_SPLITTER.indexIn(input, index);
            if (indexOfSplitter < 0) {
            return false;
            }
            index = indexOfSplitter + 1;
        }
        return true;
    }

    private fun suggest(values: List<String>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val lowerPrefix: String = builder.getRemaining().lowercase();
        values.forEach{ 
            text: String -> if (matchesSubStr(lowerPrefix, text.lowercase())) builder.suggest(text)
        }
        return builder.buildFuture();
    }


    fun registerCommands() {
        if (DEBUG_MODE) ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("event").then(
                    ClientCommands.argument("id", StringArgument.string()).suggests { _, builder ->
                        val eventList = EventResourceLoader.getAllIdStrings()
                        suggest(eventList, builder)
                    }.then(
                        ClientCommands.argument("hours", IntegerArgument.integer(1)).then(ClientCommands.argument("starter", StringArgument.string()).suggests { _, builder ->
                                val playerList: List<String> = client.connection?.onlinePlayers?.map { it.profile.name }?.filter { name -> !name.contains("§") }?.filter { name -> name.isNotBlank() }
                                    ?: emptyList()
                                suggest(playerList, builder)
                            }.executes { context ->
                                val id = StringArgument.getString(context, "id")
                                val hours = IntegerArgument.getInteger(context, "hours")
                                val starter = StringArgument.getString(context, "starter")

                                val event = EventResourceLoader.getEventFromId(id)
                                if (event != null) {
                                    CustomToasts.sendNewEventToast(event, hours, starter)
                                    context.source.sendFeedback(Component.literal("Event toast created!").withStyle(ChatFormatting.GRAY))
                                    1
                                } else {
                                    context.source.sendFeedback(Component.literal("Event $id doesn't exist").withColor(CommonColors.RED))
                                    0
                                }
                            })
                    )
                )
            )
        }
        if (DEBUG_MODE) ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("chaos").then(
                    ClientCommands.argument("type", StringArgument.word()).suggests { _, builder ->
                        val chaosList = listOf("Chaos", "Mayhem", "Doomsday")
                        suggest(chaosList, builder)
                    }.then(ClientCommands.argument("starter", StringArgument.string()).suggests { _, builder ->
                                val playerList: List<String> = client.connection?.onlinePlayers?.map { it.profile.name }?.filter { name -> !name.contains("§") }?.filter { name -> name.isNotBlank() }
                                    ?: emptyList()
                                suggest(playerList, builder)
                            }.executes { context ->
                                val type = StringArgument.getString(context, "type")
                                val starter = StringArgument.getString(context, "starter")
                                CustomToasts.sendChaosDustToast(starter, type)
                                1
                            })
                    )
                )
        }
        if (DEBUG_MODE) ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("charge").then(
                    ClientCommands.argument("id", StringArgument.string()).suggests { _, builder ->
                        val modifierList = ModifierResourceLoader.getAllIdStrings()
                        suggest(modifierList, builder)
                    }.then(
                        ClientCommands.argument("appearences", IntegerArgument.integer(1)).then(ClientCommands.argument("player", StringArgument.string()).suggests { _, builder ->
                            val playerList: List<String> = client.connection?.onlinePlayers?.map { it.profile.name }?.filter { name -> !name.contains("§") }?.filter { name -> name.isNotBlank() } ?: emptyList()
                            suggest(playerList, builder)
                        }.executes { context ->
                            val id = StringArgument.getString(context, "id")
                            val appearences = IntegerArgument.getInteger(context, "appearences")
                            val player = StringArgument.getString(context, "player")

                            val modifier = ModifierResourceLoader.getModifierFromId(id)
                            if (modifier != null) {
                                CustomToasts.sendModifierChargerToast(modifier, appearences, player)
                                context.source.sendFeedback(Component.literal("Modifier charger toast created!").withStyle(ChatFormatting.GRAY))
                                1
                            } else {
                                context.source.sendFeedback(Component.literal("Modifier $id doesn't exist").withColor(CommonColors.RED))
                                0
                            }
                        })
                    )
                )
            )
        }
        if (DEBUG_MODE) ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("modifier").then(
                    ClientCommands.argument("id", StringArgument.string()).suggests { _, builder ->
                        val modifierList = ModifierResourceLoader.getAllIdStrings()
                        suggest(modifierList, builder)
                    }.then(
                        ClientCommands.argument("charged", BooleanArgument.bool()).then(
                                ClientCommands.argument("eternal", BooleanArgument.bool()).then(
                                    ClientCommands.argument("democracy", BooleanArgument.bool()).then(
                                        ClientCommands.argument("midas", BooleanArgument.bool()).executes { context ->
                                                val id = StringArgument.getString(context, "id")
                                                val charged = BooleanArgument.getBool(context, "charged")
                                                val eternal = BooleanArgument.getBool(context, "eternal")
                                                val democracy = BooleanArgument.getBool(context, "democracy")
                                                val midas = BooleanArgument.getBool(context, "midas")

                                                val modifier = ModifierResourceLoader.getModifierFromId(id)
                                                if (modifier != null) {
                                                    ModifierManager.modifiers.addLast(ModifierInstance(modifier, charged, eternal, midas, democracy))
                                                    context.source.sendFeedback(Component.literal("Modifier added!").withStyle(ChatFormatting.GRAY))
                                                    1
                                                } else {
                                                    context.source.sendFeedback(Component.literal("Modifier $id doesn't exist").withColor(CommonColors.RED))
                                                    0
                                                }
                                })
                            )
                        )
                    )
                )
            )
        }
    }
}