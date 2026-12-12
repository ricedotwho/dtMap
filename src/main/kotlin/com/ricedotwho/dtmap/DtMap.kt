package com.ricedotwho.dtmap

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.odtheking.odin.OdinMod.mc
import com.odtheking.odin.clickgui.ClickGUI
import com.odtheking.odin.clickgui.ui.Panel
import com.odtheking.odin.config.ModuleConfig
import com.odtheking.odin.features.Module
import com.odtheking.odin.features.ModuleManager
import com.odtheking.odin.features.impl.render.ClickGUIModule
import com.ricedotwho.dtmap.config.dungeon.EspConfig
import com.ricedotwho.dtmap.config.dungeon.MapConfig
import com.ricedotwho.dtmap.config.dungeon.RoomSecrets
import com.ricedotwho.dtmap.config.dungeon.SoloClearConfig
import com.ricedotwho.dtmap.config.render.DTMapClickGUI
import com.ricedotwho.dtmap.features.*
import com.ricedotwho.dtmap.features.map.DoorEsp
import com.ricedotwho.dtmap.features.map.DungeonMap
import com.ricedotwho.dtmap.features.map.Mimic
import com.ricedotwho.dtmap.features.map.RoomData
import com.ricedotwho.dtmap.utils.DungeonMessages
import com.ricedotwho.dtmap.utils.MapImageLoader
import com.ricedotwho.dtmap.utils.Scheduler
import com.ricedotwho.dtmap.utils.TickCounters
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object DtMap : ClientModInitializer {
    val LOGGER: Logger = LoggerFactory.getLogger("dtMap")
    val zero = 0 to 0

    private val modules: List<Module> = listOf(DTMapClickGUI, MapConfig, RoomSecrets, EspConfig, SoloClearConfig)

    val clickGUI: ClickGUI by lazy {
        ClickGUI(modules.groupBy { it.category }.map { (category, modules) ->
            val data = DTMapClickGUI.panelSetting.getOrPut(category.name) {
                ClickGUIModule.PanelData(
                    category.x,
                    category.y
                )
            }
            Panel(category, modules, data)
        })
    }

    lateinit var keybindShowHud: KeyMapping

    override fun onInitializeClient() {
        MapImageLoader
        ClientLifecycleEvents.CLIENT_STARTED.register {
            RoomData
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(LiteralArgumentBuilder.literal<FabricClientCommandSource>("dtmap")
                .executes {
                    mc.schedule { mc.setScreenAndShow(clickGUI) }
                    1
                }
            )
            dispatcher.register(LiteralArgumentBuilder.literal<FabricClientCommandSource>("dtm")
                .executes {
                    mc.schedule { mc.setScreenAndShow(clickGUI) }
                    1
                }
            )
        }

        val keybindCategory = KeyMapping.Category(Identifier.fromNamespaceAndPath("dtmap", "dungeons"))

        keybindShowHud = KeyMappingHelper.registerKeyMapping(KeyMapping(
            "key.dtmap.hud",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_LALT,
            keybindCategory
        ))

        DungeonMap.register()
        DungeonMessages.register()
        Key.register()
        Scheduler.register()
        SoloClear.register()
        BloodRushInstaClear.register()
        DoorEsp.register()
        TickCounters.register()
        BloodRush.register()

        Mimic
        RedstoneKeySkullHighlight

        Leap.register()

        ModuleManager.registerModules(ModuleConfig("dtMap.json"), *modules.toTypedArray())
    }
}
