package org.dad1k1.armor_indicator.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.dad1k1.armor_indicator.config.ModConfig;
import org.dad1k1.armor_indicator.hud.ArmorHudRenderer;

public class Armor_indicatorClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        HudRenderCallback.EVENT.register(ArmorHudRenderer::render);
    }
}
