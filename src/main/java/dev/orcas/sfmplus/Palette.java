package dev.orcas.sfmplus;

import ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.network.chat.Component;
import java.util.*;
import static dev.orcas.sfmplus.Search.*;
import static org.lwjgl.glfw.GLFW.*;

final class Palette {
    private static final int ROW = 21, TOP = 50, FOOT = 18;
    private static final Type[] TABS = {Type.ALL,Type.ITEM,Type.FLUID,Type.CHEMICAL};
    private static final int INK = 0xffedf6fc, MUTED = 0xffa4baca, ACCENT = 0xff70ead2;
    final SFMTextEditScreenV1 editor;
    final EditBox search;
    final GuiEventListener previousFocus;
    private final MultilineTextField field;
    private final Font font = Minecraft.getInstance().font;
    private final List<Row> rows;
    private final int x,y,width,height,visible;
    private final boolean labels;
    private List<Row> results;
    private int tab, selected, first;

    Palette(SFMTextEditScreenV1 editor, MultilineTextField field, boolean labels, int cx, int cy) {
        this.editor = editor;
        previousFocus = editor.getFocused();
        this.field = field;
        this.labels = labels;
        visible = Math.clamp((editor.height - TOP - FOOT - 22)/ROW,1,7);
        width = Math.min(324, editor.width-12);
        height = TOP + ROW*visible + FOOT;
        x = Math.clamp(cx-12,6,Math.max(6,editor.width-width-6));
        y = Math.clamp(cy + height + 16 <= editor.height ? cy+11 : cy-height-12,6,Math.max(6,editor.height-height-6));
        if (labels) {
            var disk = editor.openContext().labelPositionHolder().labels();
            rows = new ArrayList<>();
            disk.forEach((name,blocks) -> rows.add(Row.label(name,blocks.size())));
            for (var name : Labels.inSource(field.value(),-1))
                if (!disk.containsKey(name)) rows.add(Row.label(name,0));
            rows.sort(Comparator.comparing(Row::name,String.CASE_INSENSITIVE_ORDER));
        } else {
            rows = Catalog.resources();
        }
        var hint = Component.translatable(labels ? "sfmplus.search.labels" : "sfmplus.search.resources");
        search = new EditBox(font,x+8,y+6,width-16,18,hint);
        search.setHint(hint);
        search.setMaxLength(160);
        editor.setFocused(search);
        search.setResponder(this::refresh);
        refresh("");
    }

    private void refresh(String query) {
        results = filter(rows,labels ? Type.LABEL : TABS[tab],query);
        first = selected = 0;
    }

    void move(int amount) {
        if (results.isEmpty()) return;
        selected = Math.floorMod(selected+amount,results.size());
        first = Math.min(Math.clamp(first,selected-visible+1,selected), Math.max(0,results.size()-visible));
    }

    private boolean insert(int index) {
        if (index < 0 || index >= results.size()) return false;
        field.insertText(results.get(index).insert());
        return true;
    }

    boolean key(int key,int scan,int mods) {
        switch (key) {
            case GLFW_KEY_ESCAPE -> { return true; }
            case GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER -> { return insert(selected); }
            case GLFW_KEY_DOWN -> move(1);
            case GLFW_KEY_UP -> move(-1);
            case GLFW_KEY_PAGE_DOWN -> move(visible);
            case GLFW_KEY_PAGE_UP -> move(-visible);
            case GLFW_KEY_TAB -> {
                if (!labels) {
                    tab = Math.floorMod(tab + ((mods & GLFW_MOD_SHIFT) == 0 ? 1 : -1),TABS.length);
                    refresh(search.getValue());
                }
            }
            default -> search.keyPressed(key,scan,mods);
        }
        return false;
    }

    boolean click(double mx,double my,int button) {
        if (mx<x || mx>=x+width || my<y || my>=y+height) return true;
        if (button != 0) return false;
        if (my>=y+TOP && my<y+TOP+visible*ROW) return insert(first+(int)(my-y-TOP)/ROW);
        if (!labels && my>=y+27 && my<y+TOP) {
            tab = (int)((mx-x)*TABS.length/width);
            refresh(search.getValue());
        } else search.mouseClicked(mx,my,button);
        return false;
    }

    void render(GuiGraphics g,int mx,int my,float partial) {
        g.pose().pushPose();
        g.pose().translate(0,0,400);
        g.fill(x+2,y+3,x+width+3,y+height+3,0x77000000);
        g.fill(x,y,x+width,y+height,0xff101b26);
        g.renderOutline(x,y,width,height,0xff496276);
        search.render(g,mx,my,partial);
        if (labels) g.drawString(font,I18n.get("sfmplus.labels.title"),x+9,y+32,ACCENT,false);
        else for (int i=0;i<TABS.length;i++) {
            int left = x+i*width/4;
            g.drawCenteredString(font,TABS[i].title(),left+width/8,y+31,i==tab ? ACCENT : MUTED);
            if (i==tab) g.fill(left+7,y+44,left+width/4-7,y+46,ACCENT);
        }
        if (results.isEmpty()) g.drawCenteredString(font,I18n.get("sfmplus.empty"),x+width/2,y+TOP+16,MUTED);
        for (int j=0;j<visible && first+j<results.size();j++) {
            Row row = results.get(first+j);
            int top = y+TOP+j*ROW;
            boolean active = first+j==selected;
            if (active || mx>=x && mx<x+width && my>=top && my<top+ROW)
                g.fill(x+4,top,x+width-4,top+ROW-1,active ? 0xff214956 : 0xff1e3040);
            if (active) g.fill(x+4,top,x+6,top+ROW-1,ACCENT);
            if (row.icon()!=null) row.icon().render(g,x+10,top+2);
            int start = x+(labels ? 11 : 31);
            String info = row.detail();
            int right = x+width-10-font.width(info);
            g.drawString(font,info,right,top+5,active ? ACCENT : MUTED,false);
            g.drawString(font,font.plainSubstrByWidth(row.name(),right-start-5),start,top+(labels?5:1),INK,false);
            if (!labels) g.drawString(font,font.plainSubstrByWidth(row.insert(),width-40),start,top+11,MUTED,false);
        }
        int bottom = y+height-13;
        g.drawString(font,I18n.get(labels ? "sfmplus.footer.labels" : "sfmplus.footer.resources"),x+9,bottom,MUTED,false);
        String count = (results.isEmpty()?0:selected+1)+"/"+ results.size();
        g.drawString(font,count,x+width-9-font.width(count),bottom,ACCENT,false);
        g.pose().popPose();
    }
}
