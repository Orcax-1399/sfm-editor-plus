package dev.orcas.sfmplus;

import ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1;
import ca.teamdman.sfm.client.text_editor.SFMTextEditorIntellisenseLevel;
import ca.teamdman.sfml.intellisense.IntellisenseContext;
import ca.teamdman.sfml.program_builder.ProgramBuilder;
import dev.orcas.sfmplus.mixin.EditorAccess;
import dev.orcas.sfmplus.mixin.InputAccess;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import static org.lwjgl.glfw.GLFW.*;

@Mod(value="sfmplus", dist=Dist.CLIENT)
public final class SfmPlus {
    private Palette palette;

    private int consumedKey = GLFW_KEY_UNKNOWN;

    public SfmPlus(ModContainer container, IEventBus modBus) {
        modBus.addListener(Bindings::register);
        container.registerConfig(ModConfig.Type.CLIENT, Settings.SPEC);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.HIGHEST, this::key);
        bus.addListener(EventPriority.HIGHEST, this::type);
        bus.addListener((ScreenEvent.KeyReleased.Pre e) -> {
            if (e.getKeyCode() == consumedKey) consumedKey = GLFW_KEY_UNKNOWN;
        });
        bus.addListener(EventPriority.HIGHEST, this::click);
        bus.addListener(EventPriority.HIGHEST, this::scroll);
        bus.addListener(EventPriority.HIGHEST, this::drag);
        bus.addListener(EventPriority.LOWEST, this::render);
        bus.addListener((ScreenEvent.Closing e) -> { if (active(e)) palette = null; consumedKey = GLFW_KEY_UNKNOWN; });
        bus.addListener((ScreenEvent.Init.Pre e) -> { if (active(e)) palette = null; consumedKey = GLFW_KEY_UNKNOWN; });
    }

    private boolean active(ScreenEvent e) {
        return palette != null && palette.editor == e.getScreen();
    }

    private void closePalette() {
        palette.editor.setFocused(palette.previousFocus);
        palette = null;
    }

    private void key(ScreenEvent.KeyPressed.Pre e) {
        if (!(e.getScreen() instanceof SFMTextEditScreenV1 editor)) return;
        consumedKey = GLFW_KEY_UNKNOWN;
        int key = e.getKeyCode(), mods = e.getModifiers();
        if (active(e)) {
            if (palette.key(key, e.getScanCode(), mods)) closePalette();
            e.setCanceled(true);
            return;
        }
        var action = Bindings.resolve(InputConstants.getKey(key,e.getScanCode()),mods);
        if (runAction(editor,action)) {
            e.setCanceled(true);
            // Suppress a printable remapped shortcut's own text event, never the next keystroke.
            if ((mods & (GLFW_MOD_CONTROL | GLFW_MOD_SUPER)) == 0 && key >= GLFW_KEY_SPACE && key <= GLFW_KEY_WORLD_2)
                consumedKey = key;
        }
    }

    private boolean runAction(SFMTextEditScreenV1 editor, Bindings action) {
        if (action == null || !(editor.getFocused() instanceof MultiLineEditBox box)) return false;
        var access = (EditorAccess) editor;
        var field = ((InputAccess) box).plus$field();
        var list = access.plus$list();
        boolean labels = action == Bindings.LABELS;
        if (labels || action == Bindings.RESOURCES) {
            palette = new Palette(editor, field, labels, list.getX(), list.getY());
            list.clear();
        } else if (action == Bindings.SUGGEST) {
            var build = new ProgramBuilder(field.value()).build();
            var ctx = new IntellisenseContext(build, field.cursor(), field.cursor(),
                    editor.openContext().labelPositionHolder(), SFMTextEditorIntellisenseLevel.BASIC);
            list.setItems(Completion.suggest(ctx,true));
            list.setQuery(Component.literal(build.getWordAtCursorPosition(field.cursor())));
        } else if (action == Bindings.ACCEPT
                && !field.hasSelection() && list.getSelected() != null && access.plus$accept()) {
            // SFM normally consumes the following backslash char event. Tab has no such event.
            access.plus$suppress(false);
        } else return false;
        return true;
    }

    private void type(ScreenEvent.CharacterTyped.Pre e) {
        if (consumedKey != GLFW_KEY_UNKNOWN && e.getScreen() instanceof SFMTextEditScreenV1) {
            consumedKey = GLFW_KEY_UNKNOWN;
            e.setCanceled(true);
        } else if (active(e)) {
            palette.search.charTyped(e.getCodePoint(),e.getModifiers());
            e.setCanceled(true);
        }
    }

    private void click(ScreenEvent.MouseButtonPressed.Pre e) {
        if (active(e)) {
            if (palette.click(e.getMouseX(),e.getMouseY(),e.getButton())) closePalette();
            e.setCanceled(true);
        } else if (e.getScreen() instanceof SFMTextEditScreenV1 editor) {
            int mods = (Screen.hasControlDown() ? (net.minecraft.client.Minecraft.ON_OSX ? GLFW_MOD_SUPER : GLFW_MOD_CONTROL) : 0)
                    | (Screen.hasShiftDown() ? GLFW_MOD_SHIFT : 0) | (Screen.hasAltDown() ? GLFW_MOD_ALT : 0);
            var action = Bindings.resolve(InputConstants.Type.MOUSE.getOrCreate(e.getButton()), mods);
            if (runAction(editor,action)) e.setCanceled(true);
        }
    }

    private void scroll(ScreenEvent.MouseScrolled.Pre e) {
        if (active(e)) {
            palette.move(-(int)Math.signum(e.getScrollDeltaY()));
            e.setCanceled(true);
        }
    }

    private void drag(ScreenEvent.MouseDragged.Pre e) {
        if (active(e)) e.setCanceled(true);
    }

    private void render(ScreenEvent.Render.Post e) {
        if (active(e)) palette.render(e.getGuiGraphics(),e.getMouseX(),e.getMouseY(),e.getPartialTick());
    }
}
