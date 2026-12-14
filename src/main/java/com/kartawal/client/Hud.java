// Java 21, Hud.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.Locale;

public final class Hud {
    private static LivingEntity target;
    private static long targetSeen;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        int y = 6;
        if (Module.WATERMARK.enabled) {
            pill(ctx, 6, y, "KartawaL Client  |  " + mc.getCurrentFps() + " FPS");
            y += 17;
        }
        if (Module.INFO_HUD.enabled) {
            double dx = player.getX() - player.lastX;
            double dz = player.getZ() - player.lastZ;
            pill(ctx, 6, y, String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f", player.getX(), player.getY(), player.getZ()));
            pill(ctx, 6, y + 17, String.format(Locale.ROOT, "%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
            y += 34;
        }
        if (Module.POTION_HUD.enabled) {
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                String time = effect.isInfinite() ? "∞"
                        : String.format(Locale.ROOT, "%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
                String name = effect.getEffectType().value().getName().getString();
                pill(ctx, 6, y, name + " " + (effect.getAmplifier() + 1) + "  " + time);
                y += 17;
            }
        }
        if (Module.MODULE_LIST.enabled) moduleList(ctx, w);
        if (Module.ARMOR_HUD.enabled) armor(ctx, player, w, h);
        if (Module.KEYSTROKES.enabled) keystrokes(ctx, mc, h);
        if (Module.TARGET_HUD.enabled) targetHud(ctx, mc, w, h);
    }

    private static void pill(DrawContext ctx, int x, int y, String s) {
        int width = Draw.width(s, 8, true) + 12;
        Draw.rect(ctx, x, y, width, 15, 4, 0xC00D0D0D);
        Draw.gradient(ctx, x + 3, y + 3, 2, 9, 0, Draw.RED, Draw.RED, Draw.BLUE, Draw.BLUE);
        Draw.text(ctx, s, x + 8, y + 3, 8, true, Draw.WHITE);
    }

    private static void moduleList(DrawContext ctx, int w) {
        int y = 6;
        for (Module m : Module.values()) {
            if (!m.enabled) continue;
            int width = Draw.width(m.title, 8, true) + 10;
            ctx.fill(w - width - 6, y, w - 6, y + 12, 0xB00D0D0D);
            ctx.fill(w - 6, y, w - 4, y + 12, Draw.lerp(Draw.RED, Draw.BLUE, m.ordinal() / (float) (Module.values().length - 1)));
            Draw.text(ctx, m.title, w - width - 1, y + 2, 8, true, Draw.WHITE);
            y += 12;
        }
    }

    private static void armor(DrawContext ctx, ClientPlayerEntity player, int w, int h) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = w / 2 + 12;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, x, h - 68);
            if (stack.isDamageable() && stack.getMaxDamage() > 0) {
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                Draw.text(ctx, percent + "%", x, h - 76, 6, true, Draw.lerp(Draw.RED, 0xFF40E060, percent / 100f));
            }
            x += 19;
        }
    }

    private static void keystrokes(DrawContext ctx, MinecraftClient mc, int h) {
        int x = 6;
        int y = h / 2;
        key(ctx, mc.options.forwardKey, "W", x + 22, y, 20);
        key(ctx, mc.options.leftKey, "A", x, y + 22, 20);
        key(ctx, mc.options.backKey, "S", x + 22, y + 22, 20);
        key(ctx, mc.options.rightKey, "D", x + 44, y + 22, 20);
        key(ctx, mc.options.attackKey, "LMB", x, y + 44, 31);
        key(ctx, mc.options.useKey, "RMB", x + 33, y + 44, 31);
        key(ctx, mc.options.jumpKey, "SPACE", x, y + 66, 64);
    }

    private static void key(DrawContext ctx, KeyBinding binding, String label, int x, int y, int width) {
        if (binding.isPressed()) Draw.gradient(ctx, x, y, width, 20, 4, Draw.MIX, Draw.RED, Draw.BLUE, Draw.MIX);
        else Draw.rect(ctx, x, y, width, 20, 4, 0xB00D0D0D);
        Draw.text(ctx, label, x + (width - Draw.width(label, 8, true)) / 2, y + 6, 8, true, Draw.WHITE);
    }

    private static void targetHud(DrawContext ctx, MinecraftClient mc, int w, int h) {
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity living) {
            target = living;
            targetSeen = now;
        }
        if (target == null) return;
        if (now - targetSeen > 1500 || target.isRemoved() || !target.isAlive() || target.getEntityWorld() != mc.world) {
            target = null;
            return;
        }
        float max = Math.max(1f, target.getMaxHealth());
        float health = Math.max(0f, Math.min(max, target.getHealth()));
        int x = w / 2 + 20;
        int y = h / 2 + 12;
        Draw.rect(ctx, x, y, 130, 36, 6, 0xD00D0D0D);
        String name = target.getName().getString();
        if (name.length() > 18) name = name.substring(0, 18);
        Draw.text(ctx, name, x + 8, y + 6, 9, true, Draw.WHITE);
        Draw.text(ctx, String.format(Locale.ROOT, "%.1f HP", health), x + 8, y + 18, 7, false, Draw.GRAY);
        Draw.rect(ctx, x + 8, y + 28, 114, 4, 2, Draw.BORDER);
        int bar = Math.round(114 * health / max);
        if (bar > 0) Draw.gradient(ctx, x + 8, y + 28, bar, 4, 2, Draw.RED, Draw.BLUE, Draw.RED, Draw.BLUE);
    }
}
