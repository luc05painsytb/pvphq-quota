package fr.quota.pvphq;

import net.fabricmc.api.ClientModInitializer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class QuotaMod implements ClientModInitializer {
    private static KeyMapping openKey;

    @Override public void onInitializeClient() {
        QuotaConfig.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "Ouvrir les quotas PVPHQ", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) if (mc.screen == null) mc.setScreen(new QuotaScreen(null));
        });
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> { if (!overlay) Tracker.onMessage(msg); });
        HudRenderCallback.EVENT.register((g, tick) -> Fx.render(g));
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            ScreenEvents.afterRender(screen).register(Chat::render);
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("Quotas"),
                    b -> mc.setScreen(new QuotaScreen(screen))).bounds(6, 6, 60, 20).build());
            }
        });
    }
}
