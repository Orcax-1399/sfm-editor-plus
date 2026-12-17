package dev.orcas.sfmplus;

import static dev.orcas.sfmplus.Search.*;
import java.util.*;

public class Checks {
    public static void main(String[] args) {
        String program = """
                NAME "FROM not_a_label"
                EVERY 20 TICKS DO
                    -- INPUT FROM ignored
                    INPUT iron_ingot FROM source, "原料 箱"
                    OUTPUT TO sink
                END
                """;
        var labels = Labels.inSource(program, -1);
        assert labels.equals(Set.of("source","原料 箱","sink")) : labels;
        assert !Labels.inSource(program,program.indexOf("sink")+4).contains("sink");
        assert Labels.quote("abc_123").equals("abc_123");
        assert Labels.quote("原料 箱").equals("\"原料 箱\"");
        assert Labels.quote("EVERY").equals("\"EVERY\"");
        var oxygen = new Row("氧","chemical:mekanism:oxygen",Type.CHEMICAL,0,null);
        var liquid = new Row("液态氧","fluid:mekanism:oxygen",Type.FLUID,0,null);
        var iron = new Row("铁锭","minecraft:iron_ingot",Type.ITEM,0,null);
        var rows = List.of(liquid,iron,oxygen);
        assert filter(rows,Type.ALL,"氧").getFirst()==oxygen;
        assert filter(rows,Type.FLUID,"@mek oxygen").equals(List.of(liquid));
        assert filter(rows,Type.ALL,"@mine TIEding").equals(List.of(iron));
        assert filter(rows,Type.ALL,"td").contains(iron);
        assert filter(rows,Type.ITEM,"oxygen").isEmpty();
        assert filter(rows,Type.ALL,"").size()==3;
        assert filter(rows,Type.ALL,"@mek").size()==2;
        System.out.println("Parser, quoting, search, and pinyin checks passed.");
    }
}
