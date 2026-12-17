package dev.orcas.sfmplus;

import ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import static org.lwjgl.glfw.GLFW.*;

enum Bindings {
    RESOURCES("resources", KeyModifier.CONTROL, GLFW_KEY_I),
    LABELS("labels", KeyModifier.CONTROL, GLFW_KEY_L),
    SUGGEST("suggest", KeyModifier.CONTROL, GLFW_KEY_SPACE),
    ACCEPT("accept", KeyModifier.NONE, GLFW_KEY_TAB);

    private static final IKeyConflictContext EDITOR = new IKeyConflictContext() {
        public boolean isActive() {
            return Minecraft.getInstance().screen instanceof SFMTextEditScreenV1 screen
                    && screen.getFocused() instanceof MultiLineEditBox;
        }
        public boolean conflicts(IKeyConflictContext other) { return other == this; }
    };

    private final String action;
    private final KeyModifier modifier;
    private final int code;
    private KeyMapping mapping;

    Bindings(String action, KeyModifier modifier, int code) {
        this.action = action;
        this.modifier = modifier;
        this.code = code;
    }

    static void register(RegisterKeyMappingsEvent event) {
        for (var binding : values()) {
            binding.mapping = new KeyMapping("key.sfmplus." + binding.action, EDITOR,
                    binding.modifier, InputConstants.Type.KEYSYM, binding.code, "key.categories.sfmplus");
            event.register(binding.mapping);
        }
    }

    static Bindings resolve(InputConstants.Key pressed, int mods) {
        if (!EDITOR.isActive()) return null;
        for (var binding : values()) {
            var key = binding.mapping;
            if (key == null || key.isUnbound() || !key.getKey().equals(pressed)) continue;
            int expected = switch (key.getKeyModifier()) {
                case CONTROL -> Minecraft.ON_OSX ? GLFW_MOD_SUPER : GLFW_MOD_CONTROL;
                case ALT -> GLFW_MOD_ALT;
                case SHIFT -> GLFW_MOD_SHIFT;
                case NONE -> 0;
            };
            // Match the event's modifier snapshot exactly. Shift+Tab must stay available.
            int mask = GLFW_MOD_CONTROL | GLFW_MOD_ALT | GLFW_MOD_SHIFT | GLFW_MOD_SUPER;
            if ((mods & mask) == expected || (expected == 0 && KeyModifier.isKeyCodeModifier(pressed)))
                return binding;
        }
        return null;
    }
}
