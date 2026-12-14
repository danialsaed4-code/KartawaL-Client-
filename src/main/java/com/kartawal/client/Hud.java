// Java 21, Hud.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private static LivingEntity target;
    private static long targetSeen;

    public static void render(DrawContext ctx) {
        for (HudPart part : HudPart.values()) part.visible = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null || mc.options.hudHidden) return;
        // With chat open every enabled part is shown, with sample data if it has nothing to display.
        boolean editing = mc.currentScreen instanceof ChatScreen;

        if (Module.WATERMARK.enabled) {
            pills(ctx, HudPart.WATERMARK, List.of("KartawaL Client  |  " + mc.getCurrentFps() + " FPS"));
        }
        if (Module.INFO_HUD.enabled) {
            double dx = player.getX() - player.lastX;
            double dz = player.getZ() - player.lastZ;
            pills(ctx, HudPart.INFO, List.of(
                    String.format(Locale.ROOT, "XYZ %.0f %.0f %.0f", player.getX(), player.getY(), player.getZ()),
                    String.format(Locale.ROOT, "%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20)));
        }
        if (Module.POTION_HUD.enabled) {
            List<String> lines = new ArrayList<>();
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                String time = effect.isInfinite() ? "∞"
                        : String.format(Locale.ROOT, "%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
                String name = effect.getEffectType().value().getName().getString();
                lines.add(name + " " + (effect.getAmplifier() + 1) + "  " + time);
            }
            if (lines.isEmpty() && editing) lines.add("Potion HUD  1:30");
            if (!lines.isEmpty()) pills(ctx, HudPart.POTIONS, lines);
        }
        if (Module.MODULE_LIST.enabled) moduleList(ctx);
        if (Module.ARMOR_HUD.enabled) armor(ctx, player, editing);
        if (Module.KEYSTROKES.enabled) keystrokes(ctx, mc);
        if (Module.TARGET_HUD.enabled) targetHud(ctx, mc, editing);
    }

    /** Places the part and moves the matrix to its origin. Pair with popMatrix. */
    private static void begin(DrawContext ctx, HudPart part, int width, int height) {
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        part.baseW = width;
        part.baseH = height;
        part.visible = true;
        float freeW = Math.max(0, sw - part.width());
        float freeH = Math.max(0, sh - part.height());
        if (Float.isNaN(part.fx) || Float.isNaN(part.fy)) {
            float x = switch (part) {
                case MODULE_LIST -> sw - width - 4;
                case ARMOR -> sw / 2f + 12;
                case TARGET -> sw / 2f + 20;
                default -> 6;
            };
            float y = switch (part) {
                case WATERMARK, MODULE_LIST -> 6;
                case INFO -> 23;
                case POTIONS -> 57;
                case ARMOR -> sh - 76;
                case KEYSTROKES -> sh / 2f;
                case TARGET -> sh / 2f + 12;
            };
            part.x = Math.max(0, Math.min(freeW, x));
            part.y = Math.max(0, Math.min(freeH, y));
        } else {
            part.x = part.fx * freeW;
            part.y = part.fy * freeH;
        }
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(part.x, part.y);
        m.scale(part.scale, part.scale);
    }

    private static void pills(DrawContext ctx, HudPart part, List<String> lines) {
        int width = 0;
        for (String s : lines) width = Math.max(width, Draw.width(s, 8, true) + 12);
        begin(ctx, part, width, lines.size() * 17 - 2);
        int y = 0;
        for (String s : lines) {
            Draw.rect(ctx, 0, y, Draw.width(s, 8, true) + 12, 15, 4, 0xC00D0D0D);
            Draw.gradient(ctx, 3, y + 3, 2, 9, 0, Draw.RED, Draw.RED, Draw.BLUE, Draw.BLUE);
            Draw.text(ctx, s, 8, y + 3, 8, true, Draw.WHITE);
            y += 17;
        }
        ctx.getMatrices().popMatrix();
    }

    private static void moduleList(DrawContext ctx) {
        int width = 0;
        int rows = 0;
        for (Module m : Module.values()) {
            if (!m.enabled) continue;
            width = Math.max(width, Draw.width(m.title, 8, true) + 12);
            rows++;
        }
        begin(ctx, HudPart.MODULE_LIST, width, rows * 12);
        int y = 0;
        for (Module m : Module.values()) {
            if (!m.enabled) continue;
            int row = Draw.width(m.title, 8, true) + 12;
            ctx.fill(width - row, y, width - 2, y + 12, 0xB00D0D0D);
            ctx.fill(width - 2, y, width, y + 12, Draw.lerp(Draw.RED, Draw.BLUE, m.ordinal() / (float) (Module.values().length - 1)));
            Draw.text(ctx, m.title, width - row + 5, y + 2, 8, true, Draw.WHITE);
            y += 12;
        }
        ctx.getMatrices().popMatrix();
    }

    private static void armor(DrawContext ctx, ClientPlayerEntity player, boolean editing) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        List<ItemStack> stacks = new ArrayList<>();
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getEquippedStack(slot);
            if (!stack.isEmpty()) stacks.add(stack);
        }
        if (stacks.isEmpty() && editing) {
            stacks.add(new ItemStack(Items.DIAMOND_HELMET));
            stacks.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
            stacks.add(new ItemStack(Items.DIAMOND_LEGGINGS));
            stacks.add(new ItemStack(Items.DIAMOND_BOOTS));
        }
        if (stacks.isEmpty()) return;
        begin(ctx, HudPart.ARMOR, stacks.size() * 19 - 3, 24);
        int x = 0;
        for (ItemStack stack : stacks) {
            ctx.drawItem(stack, x, 8);
            if (stack.isDamageable() && stack.getMaxDamage() > 0) {
                int percent = 100 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                Draw.text(ctx, percent + "%", x, 0, 6, true, Draw.lerp(Draw.RED, 0xFF40E060, percent / 100f));
            }
            x += 19;
        }
        ctx.getMatrices().popMatrix();
    }

    private static void keystrokes(DrawContext ctx, MinecraftClient mc) {
        begin(ctx, HudPart.KEYSTROKES, 64, 86);
        key(ctx, mc.options.forwardKey, "W", 22, 0, 20);
        key(ctx, mc.options.leftKey, "A", 0, 22, 20);
        key(ctx, mc.options.backKey, "S", 22, 22, 20);
        key(ctx, mc.options.rightKey, "D", 44, 22, 20);
        key(ctx, mc.options.attackKey, "LMB", 0, 44, 31);
        key(ctx, mc.options.useKey, "RMB", 33, 44, 31);
        key(ctx, mc.options.jumpKey, "SPACE", 0, 66, 64);
        ctx.getMatrices().popMatrix();
    }

    private static void key(DrawContext ctx, KeyBinding binding, String label, int x, int y, int width) {
        if (binding.isPressed()) Draw.gradient(ctx, x, y, width, 20, 4, Draw.MIX, Draw.RED, Draw.BLUE, Draw.MIX);
        else Draw.rect(ctx, x, y, width, 20, 4, 0xB00D0D0D);
        Draw.text(ctx, label, x + (width - Draw.width(label, 8, true)) / 2, y + 6, 8, true, Draw.WHITE);
    }

    private static void targetHud(DrawContext ctx, MinecraftClient mc, boolean editing) {
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity living) {
            target = living;
            targetSeen = now;
        }
        if (target != null && (now - targetSeen > 1500 || target.isRemoved() || !target.isAlive()
                || target.getEntityWorld() != mc.world)) {
            target = null;
        }
        if (target == null && !editing) return;
        String name = target == null ? "Target HUD" : target.getName().getString();
        if (name.length() > 18) name = name.substring(0, 18);
        float max = target == null ? 20f : Math.max(1f, target.getMaxHealth());
        float health = target == null ? 14f : Math.max(0f, Math.min(max, target.getHealth()));

        begin(ctx, HudPart.TARGET, 130, 36);
        Draw.rect(ctx, 0, 0, 130, 36, 6, 0xD00D0D0D);
        Draw.text(ctx, name, 8, 6, 9, true, Draw.WHITE);
        Draw.text(ctx, String.format(Locale.ROOT, "%.1f HP", health), 8, 18, 7, false, Draw.GRAY);
        Draw.rect(ctx, 8, 28, 114, 4, 2, Draw.BORDER);
        int bar = Math.round(114 * health / max);
        if (bar > 0) Draw.gradient(ctx, 8, 28, bar, 4, 2, Draw.RED, Draw.BLUE, Draw.RED, Draw.BLUE);
        ctx.getMatrices().popMatrix();
    }
}
