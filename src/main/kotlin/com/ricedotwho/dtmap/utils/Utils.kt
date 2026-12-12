package com.ricedotwho.dtmap.utils

import com.odtheking.odin.OdinMod.mc
import com.odtheking.odin.clickgui.settings.impl.HUDSetting
import com.odtheking.odin.clickgui.settings.impl.HudElement
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.Color
import com.ricedotwho.dtmap.DtMap
import com.ricedotwho.dtmap.features.Condition
import com.ricedotwho.dtmap.utils.settings.MultiBoolSetting
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.Shapes

fun Any?.equalsAny(vararg options: Any?): Boolean =
    options.any { this == it }

fun Player.clickSlot(containerId: Int, slotIndex: Int, button: Int = 0, clickType: ContainerInput = ContainerInput.PICKUP) {
    mc.gameMode?.handleContainerInput(containerId, slotIndex, button, clickType, this)
}

private val romanMap = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
private val numberRegex = Regex("^[0-9]+$")
fun romanToInt(s: String): Int {
    return if (s == "") 0
    else if (s.matches(numberRegex)) s.toInt()
    else {
        var result = 0
        for (i in 0 until s.length - 1) {
            val current = romanMap[s[i]] ?: 0
            val next = romanMap[s[i + 1]] ?: 0
            result += if (current < next) -current else current
        }
        result + (romanMap[s.last()] ?: 0)
    }
}

fun BlockPos.toAABB(): AABB =
    AABB(this)

fun BlockPos.box(): AABB {
    val shape = mc.level!!.getBlockState(this).getShape(mc.level!!, this)
    return (if (shape.isEmpty) Shapes.block().bounds() else shape.bounds()).move(this)
}

fun Module.dtHUD(
    name: String,
    desc: String = "",
    staticConditions: List<Condition> = mutableListOf(),
    default: MutableList<Condition> = mutableListOf(),
    availableConditions: MutableList<Condition> = Condition.entries.toMutableList(),
    toggleable: Boolean = true,
    x: Float = 10F,
    y: Float = 10F,
    scale: Float = 1f,
    block: GuiGraphicsExtractor.(example: Boolean) -> Pair<Int, Int>
): HUDSetting {
    val element = HudElement(x, y, scale, !toggleable)
    availableConditions.removeAll(staticConditions)
    val conditions = +MultiBoolSetting("$name Conditions", Condition::class.java, default = default, options = availableConditions)
    val example = { graphics: GuiGraphicsExtractor -> block(graphics, true) }
    val realBlock: GuiGraphicsExtractor.() -> Unit = {
        if (staticConditions.any { it.predicate.invoke() } || conditions.value.any { it.predicate.invoke() }) {
            this.block(false)
        } else {
            DtMap.zero
        }
    }
    return HUDSetting(name, element, toggleable, desc, this, example, realBlock)
}

fun Color.lerp(other: Color, t: Float): Color {
    return Color(
        lerp(this.red, other.red, t),
        lerp(this.blue, other.blue, t),
        lerp(this.green, other.green, t)
    )
}

fun Color.lerpAlpha(other: Color, t: Float): Color {
    return Color(
        lerp(this.red, other.red, t),
        lerp(this.blue, other.blue, t),
        lerp(this.green, other.green, t),
        lerp(this.alphaFloat, other.alphaFloat, t)
    )
}

fun lerp(a: Int, b: Int, t: Float): Int {
    return (lerp(a.toFloat() / 255F, b.toFloat() / 255F, t) * 255).toInt()
}

fun lerp(a: Float, b: Float, t: Float): Float {
    return a + (b - a) * t
}

