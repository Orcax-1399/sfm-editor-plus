package dev.orcas.sfmplus;

import mekanism.api.MekanismAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import java.util.*;

import static dev.orcas.sfmplus.Search.*;

final class Catalog {
    private static Language language;
    private static boolean inGame;
    private static List<Row> cache;

    // Only accessed from the render thread. Some mods need a world for dynamic stack names.
    static List<Row> resources() {
        boolean loaded = Minecraft.getInstance().level != null;
        if (cache != null && language == Language.getInstance() && loaded == inGame) return cache;
        List<Row> rows = new ArrayList<>();
        for (var item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            try {
                var stack = new ItemStack(item);
                String name = loaded ? stack.getHoverName().getString()
                        : Component.translatableWithFallback(item.getDescriptionId(), id).getString();
                rows.add(new Row(name,id,Type.ITEM,0,new Icon(stack,null,-1)));
            } catch (RuntimeException | LinkageError ex) {
                rows.add(new Row(id,id,Type.ITEM,0,null));
            }
        }
        for (var fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY) continue;
            String id = "fluid:" + BuiltInRegistries.FLUID.getKey(fluid);
            try {
                if (!fluid.isSource(fluid.defaultFluidState())) continue;
                var visual = IClientFluidTypeExtensions.of(fluid);
                String name = fluid.getFluidType().getDescription().getString();
                rows.add(new Row(name,id,Type.FLUID,0,new Icon(null,
                        visual.getStillTexture(),visual.getTintColor())));
            } catch (RuntimeException | LinkageError ex) {
                rows.add(new Row(id,id,Type.FLUID,0,null));
            }
        }
        if (ModList.get().isLoaded("mekanism")) Mek.add(rows);
        cache = List.copyOf(rows);
        language = Language.getInstance();
        inGame = loaded;
        return cache;
    }

    private static final class Mek {
        static void add(List<Row> rows) {
            for (var chemical : MekanismAPI.CHEMICAL_REGISTRY) {
                var key = MekanismAPI.CHEMICAL_REGISTRY.getKey(chemical);
                if (key.equals(MekanismAPI.CHEMICAL_REGISTRY.getDefaultKey())) continue;
                String id = "chemical:" + key;
                try {
                    String name = chemical.getTextComponent().getString();
                    rows.add(new Row(name,id,Type.CHEMICAL,0,new Icon(null,
                            chemical.getIcon(),chemical.getTint())));
                } catch (RuntimeException | LinkageError ex) {
                    rows.add(new Row(id,id,Type.CHEMICAL,0,null));
                }
            }
        }
    }
}
