package de.itemgroesse;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ItemGroesse implements ClientModInitializer {
    public static float scale = 1.0F;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("itemgroesse.txt");

    @Override
    public void onInitializeClient() {
        load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("itemgroesse", "main"));
        KeyMapping smaller = key("smaller", InputConstants.G, category);
        KeyMapping bigger = key("bigger", InputConstants.H, category);
        KeyMapping reset = key("reset", InputConstants.J, category);

        KeyMapping menu = key("menu", InputConstants.K, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.gui.setScreen(new GroesseScreen());
            while (smaller.consumeClick()) set(client, scale - 0.25F);
            while (bigger.consumeClick()) set(client, scale + 0.25F);
            while (reset.consumeClick()) set(client, 1.0F);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.itemgroesse." + name, code, category));
    }

    private static void set(Minecraft client, float value) {
        scale = Math.clamp(value, 0.25F, 5.0F);
        if (client.player != null) {
            client.player.sendOverlayMessage(
                    Component.translatable("itemgroesse.scale", Math.round(scale * 100)));
        }
        save();
    }

    static void save() {
        try {
            Files.writeString(FILE, Float.toString(scale));
        } catch (IOException e) {
            System.err.println("Item-Größe konnte nicht gespeichert werden: " + e);
        }
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                scale = Math.clamp(Float.parseFloat(Files.readString(FILE).trim()), 0.25F, 5.0F);
            }
        } catch (IOException | NumberFormatException e) {
            scale = 1.0F;
        }
    }
}
