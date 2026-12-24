package de.zr1everse;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;

/** Ersetzt die Glint-Textur durch die eines Packs, auf Wunsch eingefaerbt. */
public class Glint {
    private static final String ITEM = "textures/misc/enchanted_glint_item.png";
    private static final String ARMOR = "textures/misc/enchanted_glint_armor.png";
    private static boolean replaced;

    /** "" = Glint der aktiven Texture Packs, sonst Dateiname im Ordner resourcepacks. */
    public static List<String> packs() {
        List<String> names = new ArrayList<>();
        names.add("");
        File[] files = new File(Minecraft.getInstance().gameDirectory, "resourcepacks").listFiles();
        if (files == null) return names;
        for (File file : files) {
            if (read(file, ITEM) != null) names.add(file.getName());
        }
        return names;
    }

    private static byte[] read(File pack, String texture) {
        String path = "assets/minecraft/" + texture;
        try {
            if (pack.isDirectory()) {
                File file = new File(pack, path);
                return file.isFile() ? Files.readAllBytes(file.toPath()) : null;
            }
            if (!pack.getName().toLowerCase().endsWith(".zip")) return null;
            try (ZipFile zip = new ZipFile(pack)) {
                var entry = zip.getEntry(path);
                if (entry == null) return null;
                try (InputStream in = zip.getInputStream(entry)) {
                    return in.readAllBytes();
                }
            }
        } catch (IOException e) {
            return null;
        }
    }

    public static void apply() {
        Minecraft client = Minecraft.getInstance();
        boolean custom = Config.get.enabled && (!Config.get.glintPack.isEmpty() || Config.get.glintColor >= 0);
        if (replaced) {
            client.getTextureManager().release(Identifier.withDefaultNamespace(ITEM));
            client.getTextureManager().release(Identifier.withDefaultNamespace(ARMOR));
            replaced = false;
        }
        if (!custom) return;
        replace(client, ITEM);
        replace(client, ARMOR);
    }

    private static void replace(Minecraft client, String texture) {
        Identifier id = Identifier.withDefaultNamespace(texture);
        try {
            byte[] data = null;
            if (!Config.get.glintPack.isEmpty()) {
                File pack = new File(new File(client.gameDirectory, "resourcepacks"), Config.get.glintPack);
                data = read(pack, texture);
                if (data == null) data = read(pack, ITEM);
            }
            if (data == null) {
                var resource = client.getResourceManager().getResource(id);
                if (resource.isEmpty()) return;
                try (InputStream in = resource.get().open()) {
                    data = in.readAllBytes();
                }
            }
            NativeImage image = NativeImage.read(new ByteArrayInputStream(data));
            if (Config.get.glintColor >= 0) tint(image, Config.get.glintColor);
            client.getTextureManager().register(id, new DynamicTexture(() -> "zr1everse glint", image));
            replaced = true;
        } catch (IOException e) {
            System.err.println("[zR1everse] Glint nicht lesbar: " + e.getMessage());
        }
    }

    /** Helligkeit behalten, Farbe austauschen. */
    private static void tint(NativeImage image, int color) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixel(x, y);
                int light = Math.max(pixel >> 16 & 255, Math.max(pixel >> 8 & 255, pixel & 255));
                int red = (color >> 16 & 255) * light / 255;
                int green = (color >> 8 & 255) * light / 255;
                int blue = (color & 255) * light / 255;
                image.setPixel(x, y, pixel & 0xFF000000 | red << 16 | green << 8 | blue);
            }
        }
    }
}
