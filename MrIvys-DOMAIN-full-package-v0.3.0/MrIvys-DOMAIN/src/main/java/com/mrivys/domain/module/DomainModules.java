package com.mrivys.domain.module;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.mrivys.domain.module.DomainModule.Category.*;

/** Module registry and small persistent config store. */
public final class DomainModules {
    private static final List<DomainModule> MODULES = new ArrayList<>();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("mrivys-domain.json");
    private static boolean registered;

    private DomainModules() {}

    public static void registerDefaults() {
        if (registered) return;
        registered = true;

        add("Mace Status", "Shows when a mace is held and your current fall distance.", COMBAT);

        add("Movement HUD", "Shows your current movement state.", MOVEMENT);

        add("FPS Counter", "Displays your current frames per second.", RENDER);
        add("Coordinates", "Displays your current XYZ coordinates.", RENDER);
        add("Keystrokes", "Shows WASD and mouse-button activity.", RENDER);
        add("Armor HUD", "Shows equipped armor durability.", RENDER);
        add("Facing Direction", "Shows the direction you are facing.", RENDER);
        add("Potion Status", "Shows active status-effect names and durations.", PLAYER);
        add("Inventory Status", "Shows selected hotbar slot and item count.", PLAYER);
        add("World Info", "Shows the current dimension and biome.", WORLD);

        load();
    }

    private static void add(String name, String description, DomainModule.Category category) {
        MODULES.add(new DomainModule(name, description, category));
    }

    public static List<DomainModule> all() { return Collections.unmodifiableList(MODULES); }

    public static DomainModule find(String name) {
        return MODULES.stream().filter(m -> m.name().equals(name)).findFirst().orElse(null);
    }

    public static void toggle(DomainModule module) {
        module.toggle();
        save();
    }

    public static void handleKeybinds(long window) {
        for (DomainModule module : MODULES) {
            int key = module.keyCode();
            if (key < 0) continue;
            boolean down = org.lwjgl.glfw.GLFW.glfwGetKey(window, key) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
            if (down && !module.keyWasDown()) toggle(module);
            module.setKeyWasDown(down);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (DomainModule module : MODULES) {
                JsonObject value = new JsonObject();
                value.addProperty("enabled", module.enabled());
                value.addProperty("key", module.keyCode());
                root.add(module.name(), value);
            }
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG, root.toString(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[DOMAIN] Could not save config: " + exception.getMessage());
        }
    }

    private static void load() {
        if (!Files.exists(CONFIG)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(CONFIG, StandardCharsets.UTF_8)).getAsJsonObject();
            for (DomainModule module : MODULES) {
                if (!root.has(module.name())) continue;
                JsonObject value = root.getAsJsonObject(module.name());
                if (value.has("enabled")) module.setEnabled(value.get("enabled").getAsBoolean());
                if (value.has("key")) module.setKeyCode(value.get("key").getAsInt());
            }
        } catch (Exception exception) {
            System.err.println("[DOMAIN] Could not load config: " + exception.getMessage());
        }
    }
}
