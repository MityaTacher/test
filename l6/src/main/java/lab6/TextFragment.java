package lab6;

/**
 * Модель: одна строка текста и размер шрифта, которым её нужно вывести.
 */
public class TextFragment {

    private final String text;
    private final int fontSize;

    public TextFragment(String text, int fontSize) {
        this.text = text;
        this.fontSize = fontSize;
    }

    public String getText() {
        return text;
    }

    public int getFontSize() {
        return fontSize;
    }

    /** Текст, безопасный для вставки в HTML (экранирует спецсимволы). */
    public String getHtmlText() {
        StringBuilder sb = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&':  sb.append("&amp;");  break;
                case '<':  sb.append("&lt;");   break;
                case '>':  sb.append("&gt;");   break;
                case '"':  sb.append("&quot;"); break;
                case '\'': sb.append("&#39;");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }
}
