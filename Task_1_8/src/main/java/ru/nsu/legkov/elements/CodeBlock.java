package ru.nsu.legkov.elements;

import java.util.Objects;

/**
 * Блок кода с необязательным указанием языка.
 */
public class CodeBlock extends Element {
    private final String content;
    private final String language;

    /**
     * Создаёт блок кода.
     */
    public CodeBlock(String content, String language) {
        this.content = Objects.requireNonNull(content, "content");
        this.language = language;
    }

    /**
     * Создаёт блок кода.
     */
    public CodeBlock(String content) {
        this(content, null);
    }

    @Override
    public String toString() {
        int maxK = 0;
        int i = 0;

        for (char c : content.toString().toCharArray()) {
            if (c == '`') {
                i++;
            } else {
                maxK = Math.max(maxK, i);
                i = 0;
            }
        }

        maxK = Math.max(maxK, i);

        String fence = "`".repeat(Math.max(maxK + 1, 3));

        return fence + (language == null ? "" : language)
                + "\n" + content + "\n" + fence;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        CodeBlock codeBlock = (CodeBlock) other;
        return content.equals(codeBlock.content)
                && Objects.equals(language, codeBlock.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, language);
    }
}
