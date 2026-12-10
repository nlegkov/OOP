package ru.nsu.legkov;

import ru.nsu.legkov.elements.Text;
import ru.nsu.legkov.elements.listelem.Table;

/**
 * Точка входа для запуска примеров генератора Markdown.
 */
public class Main {

    /**
     * Запуск программы.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Table.Builder tableBuilder = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random");
        for (int i = 1; i <= 5; i++) {
            final var value = (int) (Math.random() * 10);
            if (value > 5) {
                tableBuilder.addRow(i, new Text.Bold(String.valueOf(value)));
            } else {
                tableBuilder.addRow(i, (int) (Math.random() * 10));
            }
        }
        System.out.println(tableBuilder.build());
    }
}
