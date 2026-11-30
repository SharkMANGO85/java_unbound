package com.java_unbound.shared.resources.types;

import com.java_unbound.shared.resources.ResourceUtilities;
import net.minecraft.resources.Identifier;

public class UIResourceUpdater {
    public static Identifier TOGGLE_ENABLED;
    public static Identifier TOGGLE_DISABLED;
    public static Identifier TOGGLE_ENABLED_HOVERED;
    public static Identifier TOGGLE_DISABLED_HOVERED;

    public static Identifier SETTINGS_ICON;

    public static Identifier BUTTON_LIGHT;
    public static Identifier BUTTON_LIGHT_HOVERED;
    public static Identifier BUTTON_LIGHT_PRESSED;

    public static Identifier BUTTON_DARK;
    public static Identifier BUTTON_DARK_HOVERED;
    public static Identifier BUTTON_DARK_PRESSED;

    public static Identifier PANORAMA_0;
    public static Identifier PANORAMA_1;
    public static Identifier PANORAMA_2;
    public static Identifier PANORAMA_3;
    public static Identifier PANORAMA_4;
    public static Identifier PANORAMA_5;

    public static void UpdateUIResources() {
        TOGGLE_ENABLED = GetTexture("toggle_on");
        TOGGLE_DISABLED = GetTexture("toggle_off");
        TOGGLE_ENABLED_HOVERED = GetTexture("toggle_on_hover");
        TOGGLE_DISABLED_HOVERED = GetTexture("toggle_off_hover");

        SETTINGS_ICON = GetTexture("icon_setting");

        BUTTON_LIGHT = GetTexture("button_borderless_light");
        BUTTON_LIGHT_HOVERED = GetTexture("button_borderless_lighthover");
        BUTTON_LIGHT_PRESSED = GetTexture("button_borderless_lightpressed");

        BUTTON_DARK = GetTexture("button_borderless_dark");
        BUTTON_DARK_HOVERED = GetTexture("button_borderless_darkhover");
        BUTTON_DARK_PRESSED = GetTexture("button_borderless_darkpressed");

        PANORAMA_0 = GetTexture("panorama_0");
        PANORAMA_1 = GetTexture("panorama_1");
        PANORAMA_2 = GetTexture("panorama_2");
        PANORAMA_3 = GetTexture("panorama_3");
        PANORAMA_4 = GetTexture("panorama_4");
        PANORAMA_5 = GetTexture("panorama_5");
    }

    private static Identifier GetTexture(String Name) {
        return ResourceUtilities.GetTextureIdentifier(null, "textures/ui/" + Name + ".png");
    }
}