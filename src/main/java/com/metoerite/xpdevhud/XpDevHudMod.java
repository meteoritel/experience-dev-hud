package com.metoerite.xpdevhud;

import com.metoerite.xpdevhud.client.hud.HudRenderer;
import com.metoerite.xpdevhud.config.HudConfig;
import com.metoerite.xpdevhud.event.XpEventTracker;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(XpDevHudMod.MOD_ID)
public class XpDevHudMod {
    public static final String MOD_ID = "xpdevhud";
    public static final Logger LOGGER = LogManager.getLogger();

    public XpDevHudMod(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(XpEventTracker.class);
        NeoForge.EVENT_BUS.register(HudRenderer.class);
        HudConfig.register(modContainer);
    }

}
