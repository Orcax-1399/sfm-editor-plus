package dev.orcas.sfmplus.mixin;

import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MultiLineEditBox.class, remap = false)
public interface InputAccess {
    @Accessor("textField") MultilineTextField plus$field();
}
