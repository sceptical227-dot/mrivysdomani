package com.mrivys.domain;

import com.mrivys.domain.hud.DomainHud;
import com.mrivys.domain.module.DomainModules;
import com.mrivys.domain.ui.DomainScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DomainClient implements ClientModInitializer {
    public static final String MOD_ID = "mrivys_domain";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static boolean menuKeyWasDown;

    @Override
    public void onInitializeClient() {
        DomainModules.registerDefaults();
        DomainHud.register();
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                screen.addRenderableWidget(Button.builder(Component.literal("MrIvy's DOMAIN"), button ->
                        client.setScreen(new DomainScreen()))
                        .bounds(scaledWidth / 2 - 100, scaledHeight / 4 + 148, 200, 20).build());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long window = client.getWindow().getWindow();
            boolean menuDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (menuDown && !menuKeyWasDown && client.screen == null) client.setScreen(new DomainScreen());
            menuKeyWasDown = menuDown;
            if (client.screen == null) DomainModules.handleKeybinds(window);
        });
        LOGGER.info("MrIvy's DOMAIN loaded. Press Right Shift to open the menu.");
    }

    public static Minecraft minecraft() { return Minecraft.getInstance(); }
}
