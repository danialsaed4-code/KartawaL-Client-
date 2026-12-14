// Java 21, KartawalClient.java, Fabric 1.21.11 (yarn), client entrypoint
package com.kartawal.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KartawalClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("KartawaL Client");
    public static KeyBinding menuKey;
    private static boolean openRequested;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("kartawal", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kartawal.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        // /kw opens the menu on touch launchers that have no Right Shift button.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                dispatcher.register(ClientCommandManager.literal("kw").executes(ctx -> {
                    openRequested = true;
                    return 1;
                }).then(ClientCommandManager.literal("reset").executes(ctx -> {
                    Config.menuX = Float.NaN;
                    Config.menuY = Float.NaN;
                    Config.menuScale = 0f;
                    for (HudPart part : HudPart.values()) part.reset();
                    Config.save();
                    return 1;
                }))));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;
            ScreenMouseEvents.allowMouseClick(screen).register((s, click) ->
                    click.button() != 0 || !HudEditor.press(click.x(), click.y()));
            ScreenMouseEvents.allowMouseRelease(screen).register((s, click) -> !HudEditor.release());
            ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, delta) ->
                    HudEditor.render(ctx, mouseX, mouseY));
            ScreenEvents.remove(screen).register(s -> HudEditor.release());
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean pressed = false;
            while (menuKey.wasPressed()) pressed = true;
            if ((pressed || openRequested) && mc.currentScreen == null) {
                openRequested = false;
                mc.setScreen(new MenuScreen());
            }
            WorldVisuals.tick(mc);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient() && player == mc.player && mc.world != null) WorldVisuals.hit(mc.world, entity);
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("kartawal", "hud"), (ctx, tickCounter) -> Hud.render(ctx));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (Module.CROSSHAIR.enabled && mc.options.getPerspective().isFirstPerson()) crosshair(ctx);
            else vanilla.render(ctx, tickCounter);
        });
    }

    private static void crosshair(DrawContext ctx) {
        int x = ctx.getScaledWindowWidth() / 2;
        int y = ctx.getScaledWindowHeight() / 2;
        ctx.fill(x - 6, y, x - 2, y + 1, Draw.RED);
        ctx.fill(x + 3, y, x + 7, y + 1, Draw.BLUE);
        ctx.fill(x, y - 6, x + 1, y - 2, Draw.MIX);
        ctx.fill(x, y + 3, x + 1, y + 7, Draw.MIX);
    }
}
