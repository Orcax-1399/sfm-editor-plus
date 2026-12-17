package dev.orcas.sfmplus;

import ca.teamdman.langs.SFMLLexer;
import ca.teamdman.sfm.client.text_editor.SFMTextEditorIntellisenseLevel;
import ca.teamdman.sfml.intellisense.*;
import java.util.*;

public final class Completion {
    public static List<IntellisenseAction> suggest(IntellisenseContext ctx, boolean manual) {
        var build = ctx.programBuildResult();
        var text = build.metadata().programString();
        int cursor = ctx.cursorPosition();
        boolean fallback = ctx.intellisenseLevel().isDisabled();
        if (fallback && !manual && (!Settings.AUTO.get() || cursor != ctx.selectionCursorPosition()
                || cursor <= 0 || cursor > text.length() || !isWord(text.charAt(cursor-1))))
            return new ArrayList<>();
        var active = fallback ? new IntellisenseContext(build, cursor, ctx.selectionCursorPosition(),
                ctx.labelPositionHolder(), SFMTextEditorIntellisenseLevel.BASIC) : ctx;
        var list = new ArrayList<>(SFMLIntellisense.getSuggestions(active));
        boolean wantsLabel = list.stream().anyMatch(a -> a instanceof SuggestedLabelIntellisenseAction
                || a instanceof SuggestedTokensIntellisenseAction t && t.nextTokenType() == SFMLLexer.STRING);
        if (wantsLabel) {
            for (var name : Labels.inSource(text,cursor)) {
                if (!ctx.labelPositionHolder().labels().containsKey(name))
                    list.add(new SuggestedLabelIntellisenseAction(name,0));
            }
        }
        // Keep normal arrows and Tab available between words when SFM's own hints are off.
        if (fallback && !manual) {
            int start = cursor;
            while (start>0 && isWord(text.charAt(start-1))) start--;
            String prefix = text.substring(start,cursor).toLowerCase(Locale.ROOT);
            list.removeIf(a -> {
                String name = a instanceof SuggestedLabelIntellisenseAction l ? l.label() : a.getComponent().getString();
                return !name.toLowerCase(Locale.ROOT).startsWith(prefix) || name.equalsIgnoreCase(prefix);
            });
        }
        return list;
    }

    private static boolean isWord(char c) { return Character.isLetterOrDigit(c) || c == '_'; }
}
