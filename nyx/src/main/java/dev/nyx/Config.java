package dev.nyx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static final String[] MODULES = {
        "FPS", "Ping", "CPS", "Koordynaty", "Klawisze", "Zbroja", "Efekty",
        "Zoom", "Fullbright", "Celownik", "Obrys bloku", "Niski ogien"
    };
    public static final int[] COLORS = {0xFFA66BFF, 0xFFFF5FA2, 0xFF4FD8FF, 0xFF6BFF8F, 0xFFFFC24F, 0xFFFFFFFF};

    public Map<String, Boolean> enabled = new LinkedHashMap<>();
    public Map<String, int[]> positions = new LinkedHashMap<>();
    public int color = 0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nyxvisuals.json");
    private static Config instance;

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public boolean on(String module) {
        return enabled.getOrDefault(module, false);
    }

    public void toggle(String module) {
        enabled.put(module, !on(module));
    }

    public int accent() {
        return COLORS[Math.floorMod(color, COLORS.length)];
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException | RuntimeException e) {
            instance = null;
        }
        if (instance == null) instance = new Config();
        for (String m : MODULES) instance.enabled.putIfAbsent(m, true);
        int y = 4;
        for (String m : new String[]{"FPS", "Ping", "CPS", "Koordynaty"}) {
            instance.positions.putIfAbsent(m, new int[]{4, y});
            y += 16;
        }
        instance.positions.putIfAbsent("Klawisze", new int[]{4, 72});
        instance.positions.putIfAbsent("Zbroja", new int[]{4, 140});
        instance.positions.putIfAbsent("Efekty", new int[]{110, 4});
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[Nyx] Nie zapisano configu: " + e.getMessage());
        }
    }
}
