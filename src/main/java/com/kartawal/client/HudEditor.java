// Java 21, HudEditor.java, Fabric 1.21.11 (yarn), client. Move and resize HUD parts while chat is open.
package com.kartawal.client;

import net.minecraft.client.gui.DrawContext;

public final class HudEditor {
    private static HudPart active;
    private static int edges;
    private static double grabX, grabY;
    private static float startX, startY, startW, startH;

    public static boolean press(double mx, double my) {
        HudPart[] parts = HudPart.values();
        for (int i = parts.length - 1; i >= 0; i--) {
            HudPart p = parts[i];
            if (!p.visible) continue;
            int hit = Resize.edges(mx, my, p.x, p.y, p.width(), p.height());
            boolean inside = mx >= p.x && mx < p.x + p.width() && my >= p.y && my < p.y + p.height();
            if (hit == 0 && !inside) continue;
            active = p;
            edges = hit;
            startX = p.x;
            startY = p.y;
            startW = p.width();
            startH = p.height();
            // Offset from the grabbed edge (or the corner when moving), so nothing jumps on press.
            grabX = mx - ((hit & Resize.RIGHT) != 0 ? p.x + startW : p.x);
            grabY = my - ((hit & Resize.BOTTOM) != 0 ? p.y + startH : p.y);
            return true;
        }
        return false;
    }

    public static boolean release() {
        if (active == null) return false;
        active = null;
        Config.save();
        return true;
    }

    public static void render(DrawContext ctx, int mouseX, int mouseY) {
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        if (active != null) {
            if (edges == 0) {
                active.moveTo((float) (mouseX - grabX), (float) (mouseY - grabY), w, h);
            } else {
                float max = Math.min(4f, Math.min((float) w / active.baseW, (float) h / active.baseH));
                Resize.Result r = Resize.apply(edges, mouseX - grabX, mouseY - grabY, startX, startY, startW, startH,
                        active.baseW, active.baseH, 0.5f, max);
                active.scale = r.scale();
                active.moveTo(r.x(), r.y(), w, h);
            }
        }
        for (HudPart p : HudPart.values()) {
            if (!p.visible) continue;
            int color = p == active ? Draw.BLUE : 0x80FFFFFF;
            int x1 = (int) p.x - 1;
            int y1 = (int) p.y - 1;
            int x2 = (int) Math.ceil(p.x + p.width()) + 1;
            int y2 = (int) Math.ceil(p.y + p.height()) + 1;
            ctx.fill(x1, y1, x2, y1 + 1, color);
            ctx.fill(x1, y2 - 1, x2, y2, color);
            ctx.fill(x1, y1, x1 + 1, y2, color);
            ctx.fill(x2 - 1, y1, x2, y2, color);
            for (int cx : new int[]{x1, x2 - 1}) {
                for (int cy : new int[]{y1, y2 - 1}) ctx.fill(cx - 1, cy - 1, cx + 2, cy + 2, color);
            }
        }
    }
}
