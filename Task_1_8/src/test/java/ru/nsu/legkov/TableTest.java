package ru.nsu.legkov;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.legkov.elements.Text;
import ru.nsu.legkov.elements.listelem.Table;

class TableTest {

    @Test
    void serializesNumbersFormattingAndAlignments() {
        var table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_CENTER, Table.ALIGN_LEFT)
                .withRowLimit(2)
                .addRow("Index", "Random", "Note")
                .addRow(1, new Text.Bold("8"), "ok")
                .build();

        assertEquals("| Index | Random | Note |\n| ---: | :---: | :--- |\n| 1 | **8** | ok |",
                table.toString());
    }

    @Test
    void escapesPipesInHeaderAndCells() {
        String slash = "\\";
        var table = new Table.Builder()
                .addRow("A | B", "C")
                .addRow(new Text.Bold("x || y"), "a" + slash + "|b")
                .addRow("a" + slash.repeat(2) + "|b", "ok")
                .build();

        assertEquals("| A \\| B | C |\n| :--- | :--- |\n| **x \\|\\| y** | a\\|b |\n"
                + "| a" + slash.repeat(3) + "|b | ok |", table.toString());
    }

    @Test
    void rejectsEmptyRowsAndWrongWidths() {
        var builder = new Table.Builder();
        assertThrows(IllegalStateException.class, builder::build);
        assertThrows(IllegalArgumentException.class, builder::addRow);
        builder.addRow("A", "B");
        assertThrows(IllegalArgumentException.class, () -> builder.addRow("C"));
        assertThrows(NullPointerException.class, () -> builder.addRow("C", null));
        assertEquals("| A | B |\n| :--- | :--- |", builder.build().toString());
    }

    @Test
    void rowLimitIncludesTheHeaderAndCanBeSetAfterRows() {
        var builder = new Table.Builder();
        assertThrows(IllegalArgumentException.class, () -> builder.withRowLimit(0));
        builder.withRowLimit(2).addRow("A").addRow("B");
        assertThrows(IllegalStateException.class, () -> builder.addRow("C"));
        builder.withRowLimit(1);
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void builderChangesDoNotAffectBuiltTable() {
        var builder = new Table.Builder().withAlignments(Table.ALIGN_RIGHT).addRow("x");
        var table = builder.build();
        final var equalTable = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT).addRow("x").build();

        builder.withAlignments(Table.ALIGN_LEFT);
        assertNotEquals(table, builder.build());
        builder.addRow("y");

        assertEquals("| x |\n| ---: |", table.toString());
        assertEquals(equalTable, table);
        assertEquals(equalTable.hashCode(), table.hashCode());
    }
}
