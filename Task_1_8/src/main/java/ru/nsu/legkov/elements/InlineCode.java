package ru.nsu.legkov.elements;

/**
 * Фрагмент кода внутри строки.
 */
public class InlineCode extends Text {
    public InlineCode(String content) {
        super(content);
    }

    @Override
    public String toString() {
        int maxK = 0;
        int i = 0;

        for (char c : super.toString().toCharArray()) {
            if (c == '`') {
                i++;
            } else {
                maxK = Math.max(maxK, i);
                i = 0;
            }
        }

        String content = super.toString();

        maxK = Math.max(maxK, i);
        String fence = "`".repeat(Math.max(maxK + 1, 1));

        if (content.startsWith("`") || content.endsWith("`")) {
            content = " " + content + " ";
        }

        return fence + content + fence;
    }
}
