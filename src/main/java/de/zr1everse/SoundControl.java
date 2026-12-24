package de.zr1everse;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Method;

/** Lautstaerke pro Sound-Gruppe. */
public class SoundControl {
    public static final String[][] GROUPS = {
            {"explosion", "Explosion"}, {"totem", "Totem Pop"}, {"sword", "Sword Hits"},
            {"mace", "Mace"}, {"shield", "Shield"}, {"anchor", "Anchor"}
    };
    private static Method idMethod;

    /** Die Methode wird ueber ihren Rueckgabetyp gesucht, nicht ueber den Namen. */
    private static Identifier id(SoundInstance sound) {
        try {
            if (idMethod == null) {
                for (Method method : SoundInstance.class.getMethods()) {
                    if (method.getParameterCount() == 0 && method.getReturnType() == Identifier.class) {
                        idMethod = method;
                        break;
                    }
                }
            }
            return idMethod == null ? null : (Identifier) idMethod.invoke(sound);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static String group(String path) {
        if (path.contains("explode") || path.equals("block.respawn_anchor.deplete")) return "explosion";
        if (path.equals("item.totem.use")) return "totem";
        if (path.startsWith("entity.player.attack")) return "sword";
        if (path.startsWith("item.mace")) return "mace";
        if (path.startsWith("item.shield")) return "shield";
        if (path.startsWith("block.respawn_anchor")) return "anchor";
        return null;
    }

    public static float factor(SoundInstance sound) {
        Identifier id = id(sound);
        if (id == null) return 1.0F;
        Status.sound = true;
        String group = group(id.getPath());
        if (!Config.get.enabled || group == null) return 1.0F;
        return Config.get.sounds.getOrDefault(group, 100) / 100.0F;
    }
}
