package dev.orcas.sfmplus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

record Icon(ItemStack item, ResourceLocation texture, int tint) {
    void render(GuiGraphics graphics, int x, int y) {
        if (item != null) {
            graphics.renderItem(item,x,y);
        } else if (texture != null) {
            var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
            graphics.blit(x,y,0,16,16,sprite,((tint>>16)&255)/255f,
                    ((tint>>8)&255)/255f,(tint&255)/255f,1f);
        }
    }
}
