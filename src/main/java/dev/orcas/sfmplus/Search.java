package dev.orcas.sfmplus;

import net.minecraft.client.resources.language.I18n;
import me.towdium.pinin.PinIn;
import java.util.*;

final class Search {
    enum Type {
        ALL, ITEM, FLUID, CHEMICAL, LABEL;

        String title() {
            return I18n.get("sfmplus.type." + name().toLowerCase(Locale.ROOT));
        }
    }

    // PinIn is supplied by Just Enough Characters. Keep its classes out of the base search path.
    private static final class Pinyin {
        private static final PinIn ENGINE = new PinIn();
        static boolean matches(String name, String term) { return ENGINE.contains(name,term); }
    }

    private static boolean pinyinAvailable = true;
    private static boolean matches(String name, String term) {
        if (name.toLowerCase(Locale.ROOT).contains(term)) return true;
        if (!pinyinAvailable || term.isEmpty() || term.charAt(0) > 127) return false;
        try {
            return Pinyin.matches(name,term);
        } catch (LinkageError | RuntimeException ex) {
            pinyinAvailable = false;
            return false;
        }
    }

    record Row(String name, String insert, Type type, int blocks, Icon icon) {
        static Row label(String name, int count) {
            return new Row(name, Labels.quote(name), Type.LABEL, count, null);
        }

        String detail() {
            if (type != Type.LABEL) return type.title();
            if (blocks == 0) return I18n.get("sfmplus.labels.unbound");
            return I18n.get(blocks == 1 ? "sfmplus.labels.single" : "sfmplus.labels.multiple",blocks);
        }

        String namespace() {
            String id = insert;
            if (type == Type.CHEMICAL || type == Type.FLUID) id = id.substring(id.indexOf(':')+1);
            int colon = id.indexOf(':');
            return colon == -1 ? "minecraft" : id.substring(0,colon);
        }
    }

    static List<Row> filter(List<Row> rows, Type type, String query) {
        String[] terms = query.strip().toLowerCase(Locale.ROOT).split("\\s+");
        List<Row> exact = new ArrayList<>(), prefix = new ArrayList<>(), other = new ArrayList<>();
        outer: for (Row row : rows) {
            if (type != Type.ALL && row.type != type) continue;
            int rank = 0;
            for (String term : terms) {
                if (term.isEmpty()) continue;
                if (term.startsWith("@") && row.type != Type.LABEL) {
                    if (!row.namespace().contains(term.substring(1))) continue outer;
                } else if (row.name.equalsIgnoreCase(term) || row.insert.equalsIgnoreCase(term)) {
                    // Exact matches come first even when the resource registry is large.
                } else if (row.name.regionMatches(true,0,term,0,term.length())
                        || row.insert.regionMatches(true,0,term,0,term.length())) {
                    rank = Math.max(rank,1);
                } else if (row.insert.toLowerCase(Locale.ROOT).contains(term)
                        || matches(row.name,term)) rank = 2;
                else continue outer;
            }
            (rank == 0 ? exact : rank == 1 ? prefix : other).add(row);
        }
        if (!query.isBlank()) {
            // Prefer short names such as 水 above longer variants that happen to match.
            var byLength = Comparator.comparingInt((Row row) -> row.name.length());
            prefix.sort(byLength);
            other.sort(byLength);
        }
        exact.addAll(prefix);
        exact.addAll(other);
        return exact;
    }
}
