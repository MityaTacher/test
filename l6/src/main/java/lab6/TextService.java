package lab6;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Бизнес-логика: чтение текстового файла с сервера и формирование
 * списка фрагментов с нужными размерами шрифта.
 */
public class TextService {

    private final List<String> lines = new ArrayList<String>();

    /** Читает все непустые строки из потока (кодировка UTF-8). */
    public TextService(InputStream in) throws IOException {
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String s;
            boolean first = true;
            while ((s = reader.readLine()) != null) {
                if (first) {
                    first = false;
                    if (s.startsWith("\uFEFF")) {   // убираем BOM, если он есть
                        s = s.substring(1);
                    }
                }
                s = s.trim();
                if (!s.isEmpty()) {
                    lines.add(s);
                }
            }
        }
    }

    /** Сколько всего строк в файле. */
    public int getTotalLines() {
        return lines.size();
    }

    /**
     * Возвращает первые count строк. Размер шрифта первой строки равен baseSize,
     * у каждой следующей он больше на step пикселей (step = 0 - все строки одинаковые).
     */
    public List<TextFragment> getFragments(int baseSize, int count, int step) {
        int n = Math.min(count, lines.size());
        List<TextFragment> result = new ArrayList<TextFragment>(n);
        for (int i = 0; i < n; i++) {
            result.add(new TextFragment(lines.get(i), baseSize + i * step));
        }
        return result;
    }
}
