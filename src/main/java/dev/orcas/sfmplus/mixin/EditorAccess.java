package dev.orcas.sfmplus.mixin;

import ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1;
import ca.teamdman.sfm.client.screen.widget.PickList;
import ca.teamdman.sfml.intellisense.IntellisenseAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = SFMTextEditScreenV1.class, remap = false)
public interface EditorAccess {
    @Accessor("suggestedActions") PickList<IntellisenseAction> plus$list();
    @Invoker("acceptSelectedIntellisenseAction") boolean plus$accept();
    @Accessor("suppressNextCharTypedForIntellisenseAccept") void plus$suppress(boolean value);
}
