// Java 21, Draw.java, Fabric 1.21.11 (yarn), client
// Only DrawContext quads and textures: no custom shaders, so mobile GL wrappers have nothing extra to translate.
package com.kartawal.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Draw {
    public static final int RED = 0xFFE8161F;
    public static final int BLUE = 0xFF0A96F0;
    public static final int MIX = 0xFF5E669D;
    public static final int PANEL = 0xF20D0D0D;
    public static final int BORDER = 0xFF1C1C1C;
    public static final int WHITE = 0xFFF0F0F0;
    public static final int GRAY = 0xFFA0A0A0;

    private static final StyleSpriteSource SEMIBOLD = new StyleSpriteSource.Font(Identifier.of("kartawal", "semibold"));
    private static final StyleSpriteSource BOLD = new StyleSpriteSource.Font(Identifier.of("kartawal", "bold"));

    public static int lerp(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = (a >>> shift) & 0xFF;
            int y = (b >>> shift) & 0xFF;
            out |= (Math.round(x + (y - x) * t) & 0xFF) << shift;
        }
        return out;
    }

    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int inset(int column, int w, int r) {
        int edge = Math.min(column, w - 1 - column);
        if (edge >= r) return 0;
        double dx = r - edge - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dx * dx));
    }

    public static void rect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            int in = inset(i, w, r);
            ctx.fill(x + i, y + in, x + i + 1, y + h - in, color);
            ctx.fill(x + w - 1 - i, y + in, x + w - i, y + h - in, color);
        }
        ctx.fill(x + r, y, x + w - r, y + h, color);
    }

    /** Rounded rect with a color per corner: top-left, top-right, bottom-left, bottom-right. */
    public static void gradient(DrawContext ctx, int x, int y, int w, int h, int r, int tl, int tr, int bl, int br) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < w; i++) {
            float t = w <= 1 ? 0 : (float) i / (w - 1);
            int in = inset(i, w, r);
            ctx.fillGradient(x + i, y + in, x + i + 1, y + h - in, lerp(tl, tr, t), lerp(bl, br, t));
        }
    }

    public static MutableText styled(String s, boolean bold) {
        return Text.literal(s).styled(style -> style.withFont(bold ? BOLD : SEMIBOLD));
    }

    public static int width(String s, float size, boolean bold) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        return (int) Math.ceil(tr.getWidth(styled(s, bold)) * size / 10f);
    }

    /** size is the font height in the current coordinate space. */
    public static void text(DrawContext ctx, String s, int x, int y, float size, boolean bold, int color) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(size / 10f, size / 10f);
        ctx.drawText(tr, styled(s, bold), 0, 0, color, false);
        m.popMatrix();
    }
}
