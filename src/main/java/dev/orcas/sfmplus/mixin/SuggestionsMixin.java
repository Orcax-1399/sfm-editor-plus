package dev.orcas.sfmplus.mixin;

import ca.teamdman.sfml.intellisense.IntellisenseAction;
import ca.teamdman.sfml.intellisense.IntellisenseContext;
import dev.orcas.sfmplus.Completion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.util.List;

@Mixin(targets = "ca.teamdman.sfm.client.screen.text_editor.SFMTextEditScreenV1$MyMultiLineEditBox", remap = false)
abstract class SuggestionsMixin {
    @Redirect(method = "onValueOrCursorChanged", at = @At(value = "INVOKE",
            target = "Lca/teamdman/sfml/intellisense/SFMLIntellisense;getSuggestions(Lca/teamdman/sfml/intellisense/IntellisenseContext;)Ljava/util/List;"))
    private List<IntellisenseAction> plus$suggest(IntellisenseContext context) {
        return Completion.suggest(context, false);
    }
}
