package com.research.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.research.client.core.Config;
import com.research.client.core.ModuleManager;
import com.research.client.gui.ClickGui;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ResearchClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());

        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.researchclient.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (ModuleManager.active()) mc.gui.setScreen(new ClickGui());
            }
        });
    }
}
