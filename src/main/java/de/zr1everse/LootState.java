package de.zr1everse;

/** Zusatzdaten am Render-Zustand eines Items am Boden. */
public interface LootState {
    void zr1$set(int percent, float spin, float bobFix, float facing, float pitch, boolean flatItem);
    void zr1$facing(float facing, float pitch);
    int zr1$percent();
    float zr1$spin();
    float zr1$bobFix();
    float zr1$yaw();
    float zr1$pitch();
    boolean zr1$flatItem();
}
