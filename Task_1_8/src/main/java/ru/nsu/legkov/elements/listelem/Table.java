package ru.nsu.legkov.elements.listelem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ru.nsu.legkov.elements.Element;
import ru.nsu.legkov.elements.Text;
import ru.nsu.legkov.elements.enam.Alignment;

/**
 * Таблица Markdown со строкой заголовков.
 */
public class Table extends Element {
    public static final Alignment ALIGN_LEFT = Alignment.LEFT;
    public static final Alignment ALIGN_CENTER = Alignment.CENTER;
    public static final Alignment ALIGN_RIGHT = Alignment.RIGHT;

    private final Alignment[] alignments;
    private final List<List<Element>> tableRows;

    private Table(Builder builder) {
        this.alignments = builder.alignments.clone();

        this.tableRows = builder.tableRows.stream()
                .map(row -> List.copyOf(row))
                .toList();
    }

    /**
     * Собирает таблицу по шагам.
     */
    public static class Builder {
        private Alignment[] alignments = new Alignment[0];
        private int rowLimit = -1;
        private final List<List<Element>> tableRows = new ArrayList<>();

        /**
         * Задаёт выравнивание столбцов по порядку.
         */
        public Builder withAlignments(Alignment... alignments) {
            Objects.requireNonNull(alignments, "alignments");

            for (Alignment alignment : alignments) {
                Objects.requireNonNull(alignment, "alignment");
            }

            this.alignments = alignments.clone();
            return this;
        }

        /**
         * Задаёт предел числа строк с учётом заголовка.
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException("Row limit must be positive");
            }
            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку из переданных ячеек.
         */
        public Builder addRow(Object... cells) {
            Objects.requireNonNull(cells, "cells");

            if (cells.length == 0) {
                throw new IllegalArgumentException("Row must contain cells");
            }

            if (!tableRows.isEmpty()
                    && cells.length != tableRows.get(0).size()) {
                throw new IllegalArgumentException(
                        "All rows must have the same number of columns"
                );
            }

            if (rowLimit != -1 && tableRows.size() >= rowLimit) {
                throw new IllegalStateException("Row limit exceeded");
            }

            List<Element> row = new ArrayList<>();

            for (Object cell : cells) {
                Objects.requireNonNull(cell, "cell");

                if (cell instanceof Element element) {
                    row.add(element);
                } else {
                    row.add(new Text(String.valueOf(cell)));
                }
            }

            tableRows.add(row);
            return this;
        }

        /**
         * Создаёт таблицу из накопленных строк.
         */
        public Table build() {
            if (tableRows.isEmpty()) {
                throw new IllegalStateException("Table must have at least one row");
            }

            if (rowLimit != -1 && tableRows.size() > rowLimit) {
                throw new IllegalStateException("Row limit exceeded");
            }

            return new Table(this);
        }
    }

    private static String escapePipes(String text) {
        StringBuilder result = new StringBuilder();
        int backslashes = 0;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '|' && backslashes % 2 == 0) {
                result.append('\\');
            }

            result.append(ch);

            if (ch == '\\') {
                backslashes++;
            } else {
                backslashes = 0;
            }
        }

        return result.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        int columns = tableRows.get(0).size();

        sb.append("|");
        for (int i = 0; i < columns; i++) {
            sb.append(" ").append(escapePipes(tableRows.get(0).get(i).toString())).append(" |");
        }
        sb.append("\n|");
        for (int i = 0; i < columns; i++) {
            switch (alignments.length > i ? alignments[i] : ALIGN_LEFT) {
                case LEFT -> sb.append(" :--- |");
                case CENTER -> sb.append(" :---: |");
                case RIGHT -> sb.append(" ---: |");
                default ->
                        throw new IllegalStateException("Unexpected value: "
                                + (alignments.length > i ? alignments[i] : ALIGN_LEFT));
            }
        }
        for (int r = 1; r < tableRows.size(); r++) {
            sb.append("\n|");
            for (int c = 0; c < columns; c++) {
                sb.append(" ").append(escapePipes(tableRows.get(r).get(c).toString())).append(" |");
            }
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Table table = (Table) other;
        return java.util.Arrays.equals(alignments, table.alignments)
                && tableRows.equals(table.tableRows);
    }

    @Override
    public int hashCode() {
        return java.util.Arrays.hashCode(alignments) * 31 + tableRows.hashCode();
    }
}