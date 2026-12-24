package de.zr1everse;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Config {
    public boolean enabled = true;
    public boolean dropProtection = true;
    public boolean inventoryLock = false;
    public boolean hotbarLock = false;
    public boolean lootOn = true;
    public int lootStyle = 0;
    public int design = 0;
    public boolean totemPopOn = true;
    public java.util.Map<String, Integer> sounds = new java.util.HashMap<>();
    public boolean lowFire = false;
    public boolean hideFire = false;
    public int fireHeight = 50;
    public boolean noFog = false;
    public boolean noFogWater = true;
    public boolean noFogLava = true;
    public String glintPack = "";
    public int glintColor = -1;
    public boolean oldHit = false;
    public boolean oldHitAll = true;
    public Set<String> oldHitItems = new HashSet<>();
    public java.util.Map<String, Integer> itemSizes = new java.util.HashMap<>();
    public int itemSize = 100;
    public int totemSize = 100;
    public int totemPopSize = 100;
    public int shieldSize = 100;
    public int menuScale = 100;
    public Set<String> protectedItems = new HashSet<>();

    public static Config get = new Config();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("zr1everse.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config loaded = new Gson().fromJson(Files.readString(file()), Config.class);
                if (loaded != null) get = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[zR1everse] Config nicht lesbar: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(get));
        } catch (IOException e) {
            System.err.println("[zR1everse] Config nicht gespeichert: " + e.getMessage());
        }
    }
}
