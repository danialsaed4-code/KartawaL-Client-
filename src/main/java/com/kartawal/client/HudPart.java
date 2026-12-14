// Java 21, HudPart.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

public enum HudPart {
    WATERMARK(Module.WATERMARK),
    INFO(Module.INFO_HUD),
    POTIONS(Module.POTION_HUD),
    MODULE_LIST(Module.MODULE_LIST),
    ARMOR(Module.ARMOR_HUD),
    KEYSTROKES(Module.KEYSTROKES),
    TARGET(Module.TARGET_HUD);

    public final Module module;

    // Saved: position as a fraction of the free screen space (NaN = default place) and scale.
    public float fx = Float.NaN;
    public float fy = Float.NaN;
    public float scale = 1f;

    // Last drawn box, in scaled GUI pixels.
    public boolean visible;
    public float x, y;
    public int baseW, baseH;

    HudPart(Module module) {
        this.module = module;
    }

    public float width() {
        return baseW * scale;
    }

    public float height() {
        return baseH * scale;
    }

    public void moveTo(float newX, float newY, int screenW, int screenH) {
        float freeW = screenW - width();
        float freeH = screenH - height();
        fx = freeW > 0 ? Math.max(0, Math.min(1, newX / freeW)) : 0;
        fy = freeH > 0 ? Math.max(0, Math.min(1, newY / freeH)) : 0;
    }

    public void reset() {
        fx = Float.NaN;
        fy = Float.NaN;
        scale = 1f;
    }
}
