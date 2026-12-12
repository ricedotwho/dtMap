package com.ricedotwho.dtmap.config.render

import com.odtheking.odin.clickgui.settings.AlwaysActive
import com.odtheking.odin.clickgui.settings.impl.MapSetting
import com.odtheking.odin.features.Module
import com.odtheking.odin.features.impl.render.ClickGUIModule
import com.ricedotwho.dtmap.DtMap

@AlwaysActive
object DTMapClickGUI : Module(
    name = "dtMap GUI",
    description = "Opens the dtMap Click GUI when the keybind is pressed."
) {
    val panelSetting by MapSetting("Panel Data", mutableMapOf<String, ClickGUIModule.PanelData>())

    override fun onKeybind() {
        mc.setScreenAndShow(DtMap.clickGUI)
    }
}
