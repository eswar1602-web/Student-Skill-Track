package util;

/** Minimal JSON string encoding for the few hand-built JSON responses in this app. */
public final class Json {
    private Json() { }

    /**
     * Returns text as a quoted JSON string literal. Besides the characters JSON requires, it escapes
     * &lt; &gt; &amp; and U+2028/U+2029, so the output is also safe if it ever lands inside HTML or a script.
     */
    public static String string(String text) {
        if (text == null) return "null";
        StringBuilder out = new StringBuilder(text.length() + 8).append('"');
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '<', '>', '&', ' ', ' ' -> out.append(String.format("\\u%04x", (int) c));
                default -> { if (c < 0x20) out.append(String.format("\\u%04x", (int) c)); else out.append(c); }
            }
        }
        return out.append('"').toString();
    }
}
