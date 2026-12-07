package lab6;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Сервлет-контроллер. Принимает параметры от клиента (размер шрифта,
 * количество строк, шаг увеличения), проверяет их, обращается к TextService
 * и передаёт результат на JSP-страницу. HTML сервлет не формирует.
 */
@WebServlet(name = "FontTextServlet", urlPatterns = {"/FontTextServlet"})
public class FontTextServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String TEXT_PATH = "/WEB-INF/text/sample.txt";

    private static final int MIN_FONT = 8;
    private static final int MAX_FONT = 72;
    private static final int MIN_LINES = 1;
    private static final int MAX_LINES = 50;
    private static final int MAX_STEP = 10;
    private static final int MAX_RESULT_FONT = 144;

    private TextService textService;

    @Override
    public void init() throws ServletException {
        try (InputStream in = getServletContext().getResourceAsStream(TEXT_PATH)) {
            if (in == null) {
                throw new ServletException("Не найден файл с текстом: " + TEXT_PATH);
            }
            textService = new TextService(in);
        } catch (IOException e) {
            throw new ServletException("Ошибка чтения файла с текстом", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Прямой заход по GET - просто показываем форму
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Integer fontSize = parse(request.getParameter("fontSize"));
        Integer lines = parse(request.getParameter("lines"));
        Integer step = parse(request.getParameter("step"));

        // Возвращаем в форму только корректно разобранные числа
        request.setAttribute("formFontSize", fontSize);
        request.setAttribute("formLines", lines);
        request.setAttribute("formStep", step);

        String error = validate(fontSize, lines, step);
        if (error != null) {
            request.setAttribute("error", error);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        List<TextFragment> fragments = textService.getFragments(fontSize, lines, step);

        if (lines > textService.getTotalLines()) {
            request.setAttribute("note", "В файле всего " + textService.getTotalLines()
                    + " непустых строк, поэтому выведены все они.");
        }
        request.setAttribute("fragments", fragments);
        request.setAttribute("fontSize", fontSize);
        request.setAttribute("lines", lines);
        request.setAttribute("step", step);

        request.getRequestDispatcher("/result.jsp").forward(request, response);
    }

    /** Возвращает текст ошибки или null, если всё корректно. */
    private String validate(Integer fontSize, Integer lines, Integer step) {
        if (fontSize == null || fontSize < MIN_FONT || fontSize > MAX_FONT) {
            return "Размер шрифта должен быть целым числом от " + MIN_FONT + " до " + MAX_FONT + " px.";
        }
        if (lines == null || lines < MIN_LINES || lines > MAX_LINES) {
            return "Количество строк должно быть целым числом от " + MIN_LINES + " до " + MAX_LINES + ".";
        }
        if (step == null || step < 0 || step > MAX_STEP) {
            return "Шаг увеличения должен быть целым числом от 0 до " + MAX_STEP + " px.";
        }
        int maxSize = fontSize + (lines - 1) * step;
        if (maxSize > MAX_RESULT_FONT) {
            return "Слишком крупный шрифт: последняя строка получилась бы " + maxSize
                    + " px (максимум " + MAX_RESULT_FONT + " px). Уменьшите размер, число строк или шаг.";
        }
        return null;
    }

    private Integer parse(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
