package org.dad1k1.armor_indicator.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir().resolve("armor_indicator.json");

    private static ModConfig INSTANCE;

    public boolean showTop = false;
    public boolean showMyArmor = true;
    public boolean showOpponentArmor = true;

    public int myArmorX = 10;
    public int myArmorY = 10;
    public int opponentArmorX = 10;
    public int opponentArmorY = 110;

    public static ModConfig getInstance() {
        if (INSTANCE == null) load();
        return INSTANCE;
    }

    public static void load() {
        try {
            File file = CONFIG_PATH.toFile();
            if (file.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    INSTANCE = GSON.fromJson(reader, ModConfig.class);
                }
            }
        } catch (Exception ignored) {}
        if (INSTANCE == null) INSTANCE = new ModConfig();
    }

    public static void save() {
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONFIG_PATH.toFile()))) {
                GSON.toJson(getInstance(), writer);
            }
        } catch (Exception ignored) {}
    }
}
