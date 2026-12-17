package dev.orcas.test;

import ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1;
import ca.teamdman.sfm.client.text_editor.SFMTextEditScreenDiskOpenContext;
import ca.teamdman.sfm.common.label.LabelPositionHolder;
import ca.teamdman.sfm.common.util.BlockPosSet;
import dev.orcas.sfmplus.mixin.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.resources.language.I18n;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.settings.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import java.nio.file.*;
import java.util.Map;
import static org.lwjgl.glfw.GLFW.*;

@Mod("sfmplustest")
public class Smoke {
    private SFMTextEditScreenV1 editor;
    private MultilineTextField field;
    private int step;
    private boolean en, mek;
    private KeyMapping resources;
    private String query, expected;
    private static final String PROGRAM = "EVERY 20 TICKS DO\n    INPUT 1000  FROM \"原料 箱\"\n    OUTPUT TO target\nEND";
    private static final int SLOT = PROGRAM.indexOf(" FROM");
    public Smoke() { NeoForge.EVENT_BUS.addListener(this::tick); }

    void key(int code,int mods) {
        var e = new ScreenEvent.KeyPressed.Pre(editor,code,0,mods);
        NeoForge.EVENT_BUS.post(e);
        if (!e.isCanceled()) editor.keyPressed(code,0,mods);
    }
    void type(String text) {
        for(char c : text.toCharArray()) {
            var e = new ScreenEvent.CharacterTyped.Pre(editor,c,0);
            NeoForge.EVENT_BUS.post(e);
            if (!e.isCanceled()) editor.charTyped(c,0);
        }
    }
    void check(boolean ok,String desc) {
        if (!ok) throw new AssertionError(desc+" | text="+field.value()+" cursor="+field.cursor()
                +" suggestions="+((EditorAccess)editor).plus$list().getItems());
        System.out.println("PASS "+desc);
    }
    void load(String text,int index) {
        field.setValue(text);
        field.setSelecting(false);
        field.seekCursor(Whence.ABSOLUTE,index);
    }
    void shot(String name) throws Exception {
        try (var image = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) {
            image.writeToFile(Path.of(name+".png").toFile());
        }
    }
    void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.getOverlay()!=null || (step==0 && !(mc.screen instanceof TitleScreen))) return;
        try {
            switch(step++) {
                case 0 -> {
                    en = mc.getLanguageManager().getSelected().equals("en_us");
                    mek = ModList.get().isLoaded("mekanism");
                    query = mek ? (en ? "Oxygen" : "氧") : (en ? "Iron Ingot" : "铁锭");
                    expected = mek ? "chemical:mekanism:oxygen" : "minecraft:iron_ingot";
                    var mappings = Arrays.stream(mc.options.keyMappings)
                            .filter(k -> k.getCategory().equals("key.categories.sfmplus")).toList();
                    if (mappings.size()!=4 || mappings.stream().anyMatch(k -> k.getKeyConflictContext().isActive()))
                        throw new AssertionError("Key contexts in title screen");
                    resources = mappings.stream().filter(k -> k.getName().equals("key.sfmplus.resources"))
                            .findFirst().orElseThrow();
                    if (!I18n.get(resources.getName()).equals(en ? "Search resources" : "搜索资源"))
                        throw new AssertionError("Locale " + mc.getLanguageManager().getSelected());
                    System.out.println("PASS four registered actions, localized and inactive on title");
                    var probe = new ScreenEvent.KeyPressed.Pre(mc.screen,GLFW_KEY_I,0,GLFW_MOD_CONTROL);
                    NeoForge.EVENT_BUS.post(probe);
                    if (probe.isCanceled()) throw new AssertionError("Intercepted title shortcut");
                    System.out.println("PASS title keyboard events left alone");
                    var labels = new LabelPositionHolder(Map.of("electrolyzer",new BlockPosSet(new long[]{1,2}),
                            "储罐 1",new BlockPosSet(new long[]{3})));
                    editor = new SFMTextEditScreenV1(new SFMTextEditScreenDiskOpenContext(PROGRAM,labels,
                            text -> { throw new AssertionError("Unexpected save"); }));
                    mc.setScreen(editor);
                    field = ((InputAccess)editor.getFocused()).plus$field();
                    load(PROGRAM,SLOT);
                }
                case 5 -> {
                    check(resources.getKeyConflictContext().isActive(),"editor context active");
                    key(GLFW_KEY_I,2);
                    check(!resources.getKeyConflictContext().isActive(),"inactive inside palette");
                    type(query);
                    check(field.value().equals(PROGRAM),"search input isolated");
                }
                case 12 -> {
                    shot("search");
                    key(GLFW_KEY_ENTER,0);
                    check(field.value().equals(PROGRAM.replace("1000  ","1000 "+expected+" ")), "resource insertion");
                    check(field.cursor()==SLOT+expected.length(),"cursor restored");
                    load(PROGRAM,SLOT);
                    key(GLFW_KEY_I,2); key(GLFW_KEY_TAB,0); key(GLFW_KEY_TAB,0); type("water"); key(GLFW_KEY_ENTER,0);
                    check(field.value().contains("fluid:minecraft:water"),"fluid");
                    load(PROGRAM,SLOT); key(GLFW_KEY_I,2); type(!en && ModList.get().isLoaded("jecharacters") ? "tieding" : "minecraft:iron_ingot"); key(GLFW_KEY_ENTER,0);
                    check(field.value().contains("minecraft:iron_ingot"),"item search");
                    load(PROGRAM,PROGRAM.indexOf("target")); field.setSelecting(true);
                    field.seekCursor(Whence.RELATIVE,6); field.setSelecting(false);
                    key(GLFW_KEY_L,2);
                }
                case 18 -> {
                    shot("labels");
                    type("储罐"); key(GLFW_KEY_ENTER,0);
                    check(field.value().equals(PROGRAM.replace("target","\"储罐 1\"")),"selected range and quoting");
                    load(PROGRAM,SLOT); key(GLFW_KEY_L,2); type("target"); key(GLFW_KEY_ENTER,0);
                    check(field.value().contains("1000 target FROM"),"source label");
                    load(PROGRAM,SLOT); key(GLFW_KEY_I,2); type("absent"); key(GLFW_KEY_ESCAPE,0);
                    check(field.value().equals(PROGRAM) && field.cursor()==SLOT,"cancel preserves source");
                    load("",0); type("eve");
                    check(!((EditorAccess)editor).plus$list().isEmpty(),"auto-complete from OFF");
                    key(GLFW_KEY_TAB,0);
                    check(field.value().toUpperCase().startsWith("EVERY"),"Tab accepts keyword");
                    type("x"); check(field.value().contains("x"),"no lost character");
                    load("",0); key(GLFW_KEY_TAB,0); check(!field.value().isEmpty() && field.value().isBlank(),"Tab fallback");
                    load("EVERY 20 TICKS DO\n INPUT FROM \nEND",30);
                    key(GLFW_KEY_SPACE,2);
                    check(!((EditorAccess)editor).plus$list().isEmpty(),"manual suggestions");
                    type("ele");
                }
                case 24 -> {
                    shot("complete"); key(GLFW_KEY_TAB,0);
                    check(field.value().contains("FROM electrolyzer"),"disk autocomplete");
                    load("EVERY 20 TICKS DO\n INPUT FROM my_chest\n OUTPUT TO \nEND", "EVERY 20 TICKS DO\n INPUT FROM my_chest\n OUTPUT TO ".length());
                    type("my_c"); key(GLFW_KEY_TAB,0);
                    check(field.value().contains("OUTPUT TO my_chest"), "unbound source autocomplete");
                    check(editor.getFocused() instanceof MultiLineEditBox, "editor focus restored");
                    resources.setKeyModifierAndCode(KeyModifier.ALT,InputConstants.Type.KEYSYM.getOrCreate(GLFW_KEY_R));
                    KeyMapping.resetMapping();
                    key(GLFW_KEY_I,2);
                    check(editor.getFocused() instanceof MultiLineEditBox, "old shortcut released");
                    key(GLFW_KEY_R,GLFW_MOD_ALT|GLFW_MOD_SHIFT);
                    check(editor.getFocused() instanceof MultiLineEditBox, "extra modifiers ignored");
                    key(GLFW_KEY_R,GLFW_MOD_ALT);
                    check(editor.getFocused() instanceof EditBox, "remapped Alt+R");
                    key(GLFW_KEY_ESCAPE,0);
                    resources.setKeyModifierAndCode(KeyModifier.NONE,InputConstants.UNKNOWN);
                    key(GLFW_KEY_R,GLFW_MOD_ALT);
                    check(editor.getFocused() instanceof MultiLineEditBox, "unbound shortcut");
                    resources.setKeyModifierAndCode(KeyModifier.NONE,InputConstants.Type.MOUSE.getOrCreate(4));
                    var mouse = new ScreenEvent.MouseButtonPressed.Pre(editor,0,0,4);
                    NeoForge.EVENT_BUS.post(mouse);
                    check(mouse.isCanceled() && editor.getFocused() instanceof EditBox, "mouse binding");
                    key(GLFW_KEY_ESCAPE,0);
                    resources.setKeyModifierAndCode(KeyModifier.NONE,InputConstants.Type.KEYSYM.getOrCreate(GLFW_KEY_P));
                    key(GLFW_KEY_P,0); type("pw");
                    check(editor.getFocused() instanceof EditBox edit && edit.getValue().equals("w"),"no printable shortcut leakage");
                    key(GLFW_KEY_ESCAPE,0);
                    resources.setKeyModifierAndCode(resources.getDefaultKeyModifier(),resources.getDefaultKey());
                    KeyMapping.resetMapping();
                    mc.options.save();
                    check(Files.readString(Path.of("options.txt")).contains("key_key.sfmplus.resources:key.keyboard.i:CONTROL"), "key persisted");
                    if (!mek) {
                        var controls = new KeyBindsScreen(new TitleScreen(),mc.options);
                        mc.setScreen(controls);
                        var list = controls.children().stream().filter(KeyBindsList.class::isInstance)
                                .map(KeyBindsList.class::cast).findFirst().orElseThrow();
                        String category = "";
                        int index = 0;
                        for (var mapping : Arrays.stream(mc.options.keyMappings).sorted().toList()) {
                            if (mapping.getCategory().equals(resources.getCategory())) break;
                            if (!category.equals(mapping.getCategory())) index++;
                            category = mapping.getCategory();
                            index++;
                        }
                        list.setScrollAmount(Math.max(0,20 * (index - 3)));
                    }
                }
                case 30 -> {
                    if (!mek) {
                        shot("controls");
                        check(!resources.getKeyConflictContext().isActive(), "inactive on controls screen");
                    }
                    Files.writeString(Path.of("passed"),"OK");
                    mc.stop();
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
            mc.stop();
        }
    }
}
