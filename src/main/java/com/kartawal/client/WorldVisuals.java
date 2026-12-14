// Java 21, WorldVisuals.java, Fabric 1.21.11 (yarn), client
// Built on client-side particles: no world render pipeline and no mixins.
package com.kartawal.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class WorldVisuals {
    private static final class Circle {
        final double x, y, z;
        int age;

        Circle(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final List<Circle> CIRCLES = new ArrayList<>();
    private static ClientWorld lastWorld;
    private static boolean wasOnGround;
    private static int ticks;

    private static DustParticleEffect dust(float t) {
        return new DustParticleEffect(Draw.lerp(Draw.RED, Draw.BLUE, t) & 0xFFFFFF, 0.8f);
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        ClientWorld world = mc.world;
        if (world != lastWorld) {
            CIRCLES.clear();
            lastWorld = world;
        }
        if (p == null || world == null || mc.isPaused()) return;
        ticks++;

        boolean onGround = p.isOnGround();
        if (Module.JUMP_CIRCLES.enabled && wasOnGround && !onGround && p.getVelocity().y > 0 && CIRCLES.size() < 8) {
            CIRCLES.add(new Circle(p.getX(), p.lastY + 0.05, p.getZ()));
        }
        wasOnGround = onGround;

        for (Iterator<Circle> it = CIRCLES.iterator(); it.hasNext(); ) {
            Circle c = it.next();
            if (c.age % 2 == 0) {
                double radius = 0.3 + c.age * 0.14;
                for (int i = 0; i < 28; i++) {
                    double a = Math.PI * 2 * i / 28;
                    world.addParticleClient(dust(i / 28f), c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 0, 0, 0);
                }
            }
            if (++c.age > 10) it.remove();
        }

        double dx = p.getX() - p.lastX;
        double dz = p.getZ() - p.lastZ;
        boolean thirdPerson = !mc.options.getPerspective().isFirstPerson();
        if (Module.TRAILS.enabled && dx * dx + dz * dz > 0.001) {
            // In first person the trail stays behind the camera.
            world.addParticleClient(dust((ticks % 20) / 19f), p.getX() - dx * 2, p.getY() + (thirdPerson ? 0.6 : 0.1), p.getZ() - dz * 2, 0, 0, 0);
        }
        if (Module.AURA.enabled && ticks % 2 == 0) {
            double a = ticks * 0.25;
            for (int i = 0; i < 2; i++) {
                double angle = a + Math.PI * i;
                world.addParticleClient(ParticleTypes.END_ROD, p.getX() + Math.cos(angle) * 0.9,
                        p.getY() + 0.3 + (ticks % 40) * 0.035, p.getZ() + Math.sin(angle) * 0.9, 0, 0, 0);
            }
        }
    }

    public static void hit(ClientWorld world, Entity entity) {
        if (!Module.HIT_PARTICLES.enabled) return;
        double y = entity.getY() + entity.getHeight() * 0.6;
        var random = entity.getRandom();
        for (int i = 0; i < 16; i++) {
            world.addParticleClient(i % 2 == 0 ? ParticleTypes.CRIT : ParticleTypes.ENCHANTED_HIT,
                    entity.getX(), y, entity.getZ(),
                    (random.nextDouble() - 0.5), random.nextDouble() * 0.5, (random.nextDouble() - 0.5));
        }
    }
}
