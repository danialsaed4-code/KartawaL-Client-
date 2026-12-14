// Java 21, Module.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

public enum Module {
    WATERMARK("Watermark", "Название клиента и FPS", true),
    MODULE_LIST("Module List", "Список включённых функций", true),
    TARGET_HUD("Target HUD", "Информация о цели перед вами", true),
    ARMOR_HUD("Armor HUD", "Прочность надетой брони", true),
    KEYSTROKES("Keystrokes", "Нажатые клавиши на экране", false),
    INFO_HUD("Info HUD", "Координаты и скорость", true),
    POTION_HUD("Potion HUD", "Активные эффекты и время", true),
    CROSSHAIR("Crosshair", "Градиентный прицел", false),
    JUMP_CIRCLES("Jump Circles", "Круги под ногами при прыжке", true),
    TRAILS("Trails", "Шлейф за вашим игроком", false),
    AURA("Aura", "Частицы вращаются вокруг вас", false),
    HIT_PARTICLES("Hit Particles", "Эффект частиц при ударе", true);

    public final String title;
    public final String description;
    public boolean enabled;

    Module(String title, String description, boolean enabled) {
        this.title = title;
        this.description = description;
        this.enabled = enabled;
    }
}
