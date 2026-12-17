package dev.orcas.sfmplus;

import ca.teamdman.langs.SFMLLexer;
import ca.teamdman.langs.SFMLParser;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import java.util.*;

final class Labels {
    // Parse separately: resetting the editor's token stream interferes with SFM's completion core.
    static Set<String> inSource(String program, int skipCursor) {
        var lexer = new SFMLLexer(CharStreams.fromString(program));
        lexer.removeErrorListeners();
        var parser = new SFMLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        var result = new LinkedHashSet<String>();
        int skip = skipCursor < 0 ? -1 : program.codePointCount(0, Math.min(skipCursor, program.length()));
        collect(parser.program(), skip, result);
        return result;
    }

    private static void collect(ParseTree node, int skip, Set<String> result) {
        if (node instanceof SFMLParser.LabelContext label) {
            Token token = label.getStart();
            if (token == null || token != label.getStop() || token.getType() == Token.EOF
                    || (skip >= token.getStartIndex() && skip <= token.getStopIndex()+1)) return;
            String raw = token.getText();
            if (!raw.equals(label.getText())) return;
            if (token.getType() == SFMLLexer.STRING)
                raw = raw.substring(1, raw.length()-1).replace("\\\"", "\"");
            if (!raw.isBlank() && !raw.contains("*")) result.add(raw);
            return;
        }
        for (int i=0; i<node.getChildCount(); i++) collect(node.getChild(i), skip, result);
    }

    static String quote(String label) {
        var lexer = new SFMLLexer(CharStreams.fromString(label));
        lexer.removeErrorListeners();
        Token token = lexer.nextToken();
        if (token.getType() == SFMLLexer.IDENTIFIER && label.equals(token.getText()) && !label.contains("*"))
            return label;
        return "\"" + label.replace("\"", "\\\"") + "\"";
    }
}
