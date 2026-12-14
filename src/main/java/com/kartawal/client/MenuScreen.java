// Java 21, MenuScreen.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MenuScreen extends Screen {
    // Layout is in pixels of the 607x503 reference menu, scaled to fit the window.
    private static final int W = 607;
    private static final int H = 503;
    private static final int SIDE = 169;
    private static final int CARD_W = 196;
    private static final int CARD_H = 56;
    private static final Identifier AVATAR = Identifier.of("kartawal", "textures/avatar.png");

    private String query = "";
    private boolean dragging;
    private int resizeEdges;
    private double grabX;
    private double grabY;
    private float startX, startY, startW, startH;

    public MenuScreen() {
        super(Text.literal("KartawaL Client"));
    }

    private float maxScale() {
        return Math.min((width - 4f) / W, (height - 4f) / H);
    }

    private float scale() {
        float wanted = Config.menuScale > 0 ? Config.menuScale : 0.55f;
        return Math.min(wanted, maxScale());
    }

    private float left() {
        float free = Math.max(0, width - W * scale());
        return Float.isNaN(Config.menuX) ? free / 2 : Math.max(0, Math.min(free, Config.menuX));
    }

    private float top() {
        float free = Math.max(0, height - H * scale());
        return Float.isNaN(Config.menuY) ? free / 2 : Math.max(0, Math.min(free, Config.menuY));
    }

    private List<Module> visibleModules() {
        String q = query.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : Module.values()) {
            if (m.title.toLowerCase(Locale.ROOT).contains(q) || m.description.toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        }
        return out;
    }

    private static boolean inside(double px, double py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (Config.blur) applyBlur(ctx);
        ctx.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(left(), top());
        m.scale(scale(), scale());
        double mx = (mouseX - left()) / scale();
        double my = (mouseY - top()) / scale();

        Draw.rect(ctx, -2, -2, W + 4, H + 4, 16, 0x50000000);
        Draw.rect(ctx, 0, 0, W, H, 14, Draw.PANEL);
        ctx.fill(SIDE, 0, SIDE + 1, H, Draw.BORDER);
        ctx.fill(SIDE + 1, 59, W, 60, Draw.BORDER);

        Draw.gradient(ctx, 7, 6, 48, 48, 8, Draw.RED, Draw.MIX, Draw.MIX, Draw.BLUE);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, AVATAR, 9, 8, 0f, 0f, 44, 44, 128, 128, 128, 128);
        Draw.text(ctx, "KartawaL", 61, 14, 20, true, Draw.WHITE);
        Draw.text(ctx, "Client", 61, 33, 15, true, Draw.GRAY);

        Draw.text(ctx, "Основные", 10, 68, 11, true, Draw.GRAY);
        Draw.gradient(ctx, 7, 87, 153, 38, 8, 0xFFB33850, 0xFF3A7AC0, 0xFFB33850, 0xFF3A7AC0);
        eye(ctx, 15, 100);
        Draw.text(ctx, "Visuals", 42, 99, 14, true, Draw.WHITE);

        boolean overExit = inside(mx, my, 7, 462, 153, 34);
        Draw.rect(ctx, 11, 470, 22, 22, 11, overExit ? Draw.WHITE : Draw.GRAY);
        Draw.rect(ctx, 15, 474, 14, 14, 7, Draw.PANEL);
        ctx.fill(20, 472, 24, 481, Draw.PANEL);
        ctx.fill(21, 473, 23, 481, Draw.GRAY);
        Draw.text(ctx, "Выйти", 39, 475, 14, true, overExit ? Draw.WHITE : Draw.GRAY);

        Draw.rect(ctx, 177, 15, 362, 30, 8, Draw.BORDER);
        Draw.rect(ctx, 178, 16, 360, 28, 7, 0xFF0F0F0F);
        Draw.rect(ctx, 185, 23, 11, 11, 5, Draw.WHITE);
        Draw.rect(ctx, 187, 25, 7, 7, 3, 0xFF0F0F0F);
        for (int i = 0; i < 5; i++) ctx.fill(194 + i, 32 + i, 196 + i, 34 + i, Draw.WHITE);
        Draw.text(ctx, query.isEmpty() ? "Поиск" : query + "_", 204, 23, 12, true, query.isEmpty() ? Draw.GRAY : Draw.WHITE);

        if (Config.blur) Draw.gradient(ctx, 547, 17, 50, 26, 8, Draw.RED, Draw.MIX, Draw.MIX, Draw.BLUE);
        else Draw.rect(ctx, 547, 17, 50, 26, 8, Draw.BORDER);
        Draw.text(ctx, "Blur", 572 - Draw.width("Blur", 12, true) / 2, 23, 12, true, Draw.WHITE);

        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            card(ctx, list.get(i), cardX(i), cardY(i), mx, my);
        }
        m.popMatrix();
    }

    private static int cardX(int i) {
        return 178 + (i % 2) * (CARD_W + 11);
    }

    private static int cardY(int i) {
        return 71 + (i / 2) * (CARD_H + 13);
    }

    private static void card(DrawContext ctx, Module module, int x, int y, double mx, double my) {
        boolean hover = inside(mx, my, x, y, CARD_W, CARD_H);
        if (module.enabled) {
            Draw.rect(ctx, x - 3, y - 3, CARD_W + 6, CARD_H + 6, 10, 0x283A7AC0);
            Draw.gradient(ctx, x, y, CARD_W, CARD_H, 8, Draw.MIX, Draw.RED, Draw.BLUE, Draw.MIX);
        } else {
            Draw.rect(ctx, x, y, CARD_W, CARD_H, 8, hover ? 0xFF333333 : Draw.BORDER);
            Draw.rect(ctx, x + 1, y + 1, CARD_W - 2, CARD_H - 2, 7, 0xFF0F0F0F);
        }
        Draw.text(ctx, module.title, x + 9, y + 8, 16, true, Draw.WHITE);
        float size = Math.min(10f, 10f * (CARD_W - 14) / Math.max(1, Draw.width(module.description, 10, true)));
        Draw.text(ctx, module.description, x + 9, y + 32, size, true, Draw.WHITE);
    }

    private static void eye(DrawContext ctx, int x, int y) {
        Draw.rect(ctx, x, y + 1, 20, 12, 6, Draw.WHITE);
        Draw.rect(ctx, x + 6, y + 3, 8, 8, 4, 0xFF76547F);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        startX = left();
        startY = top();
        startW = W * scale();
        startH = H * scale();
        resizeEdges = Resize.edges(click.x(), click.y(), startX, startY, startW, startH);
        if (resizeEdges != 0) {
            grabX = click.x() - ((resizeEdges & Resize.RIGHT) != 0 ? startX + startW : startX);
            grabY = click.y() - ((resizeEdges & Resize.BOTTOM) != 0 ? startY + startH : startY);
            return true;
        }
        double mx = (click.x() - left()) / scale();
        double my = (click.y() - top()) / scale();
        if (inside(mx, my, 7, 462, 153, 34)) {
            close();
            return true;
        }
        if (inside(mx, my, 547, 17, 50, 26)) {
            Config.blur = !Config.blur;
            Config.save();
            return true;
        }
        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            if (inside(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
                list.get(i).enabled = !list.get(i).enabled;
                Config.save();
                return true;
            }
        }
        if (inside(mx, my, 0, 0, SIDE, 60)) {
            dragging = true;
            grabX = click.x() - startX;
            grabY = click.y() - startY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (resizeEdges != 0) {
            Resize.Result r = Resize.apply(resizeEdges, click.x() - grabX, click.y() - grabY,
                    startX, startY, startW, startH, W, H, 0.2f, maxScale());
            Config.menuScale = r.scale();
            Config.menuX = r.x();
            Config.menuY = r.y();
            return true;
        }
        if (!dragging) return false;
        Config.menuX = (float) (click.x() - grabX);
        Config.menuY = (float) (click.y() - grabY);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging || resizeEdges != 0) Config.save();
        dragging = false;
        resizeEdges = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (KartawalClient.menuKey.matchesKey(input) && query.isEmpty()) {
            close();
            return true;
        }
        if (input.key() == 259 && !query.isEmpty()) { // GLFW_KEY_BACKSPACE
            query = query.substring(0, query.offsetByCodePoints(query.length(), -1));
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (query.length() < 24) query += Character.toString(input.codepoint());
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
