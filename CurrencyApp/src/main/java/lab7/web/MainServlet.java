package lab7.web;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lab7.dao.DaoException;
import lab7.model.Currency;
import lab7.model.ExchangeRate;
import lab7.model.RateStatistics;
import lab7.service.CurrencyService;
import lab7.service.ValidationException;

/**
 * Единственный сервлет приложения (контроллер). Определяет действие по параметру
 * action, вызывает сервис и передаёт данные на JSP-страницу. HTML здесь не формируется.
 * <p>
 * GET:  list, history, addRateForm, addCurrencyForm, convert, lang
 * POST: addRate, addCurrency, deleteRate  (после успеха - redirect, шаблон PRG)
 */
@WebServlet(name = "MainServlet", urlPatterns = {"/app"})
public class MainServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String JSP_DIR = "/WEB-INF/jsp/";
    private static final int DEFAULT_HISTORY_DAYS = 30;

    private CurrencyService service;

    @Override
    public void init() throws ServletException {
        service = (CurrencyService) getServletContext().getAttribute(AppContextListener.SERVICE_ATTR);
        if (service == null) {
            throw new ServletException("Сервис не инициализирован. Проверьте лог запуска: подключение к БД.");
        }
    }

    // ---------------------------------------------------------------- GET

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }
        try {
            switch (action) {
                case "history":
                    showHistory(req, resp);
                    break;
                case "addRateForm":
                    showAddRateForm(req, resp);
                    break;
                case "addCurrencyForm":
                    forward(req, resp, "addCurrency.jsp", "title.addCurrency");
                    break;
                case "convert":
                    showConvert(req, resp);
                    break;
                case "lang":
                    changeLanguage(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (DaoException e) {
            throw new ServletException(e);      // попадёт на error.jsp (см. web.xml)
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        req.setAttribute("rates", service.getLatestRates());
        forward(req, resp, "list.jsp", "title.list");
    }

    private void showHistory(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        List<Currency> currencies = service.getCurrencies();
        req.setAttribute("currencies", currencies);

        Integer currencyId = parseInt(req.getParameter("currencyId"));
        if (currencyId == null && !currencies.isEmpty()) {
            currencyId = currencies.get(0).getId();
        }
        req.setAttribute("selectedCurrencyId", currencyId);

        LocalDate today = LocalDate.now();
        String fromStr = req.getParameter("from");
        String toStr = req.getParameter("to");
        LocalDate from = isBlank(fromStr) ? today.minusDays(DEFAULT_HISTORY_DAYS) : parseDate(fromStr);
        LocalDate to = isBlank(toStr) ? today : parseDate(toStr);

        String errorKey = null;
        if (from == null || to == null) {
            errorKey = "err.date";
            if (from == null) {
                from = today.minusDays(DEFAULT_HISTORY_DAYS);
            }
            if (to == null) {
                to = today;
            }
        } else if (from.isAfter(to)) {
            errorKey = "err.dateRange";
        }
        req.setAttribute("from", from.toString());
        req.setAttribute("to", to.toString());

        if (errorKey != null) {
            req.setAttribute("errorKey", errorKey);
        } else if (currencyId != null) {
            Currency currency = service.getCurrency(currencyId);
            if (currency != null) {
                List<ExchangeRate> rates = service.getHistory(currencyId, from, to);
                req.setAttribute("currency", currency);
                req.setAttribute("rates", rates);
                req.setAttribute("stats", RateStatistics.of(rates));
            }
        }
        forward(req, resp, "history.jsp", "title.history");
    }

    private void showAddRateForm(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        req.setAttribute("currencies", service.getCurrencies());
        req.setAttribute("selectedCurrencyId", parseInt(req.getParameter("currencyId")));
        req.setAttribute("today", LocalDate.now().toString());
        forward(req, resp, "addRate.jsp", "title.addRate");
    }

    private void showConvert(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        List<Currency> currencies = service.getCurrencies();
        req.setAttribute("currencies", currencies);

        String from = req.getParameter("from");
        String to = req.getParameter("to");
        if (isBlank(from)) {
            from = CurrencyService.BASE_CODE;
        }
        if (isBlank(to)) {
            to = currencies.isEmpty() ? CurrencyService.BASE_CODE : currencies.get(0).getCode();
        }
        req.setAttribute("fromCode", from);
        req.setAttribute("toCode", to);

        String amountStr = req.getParameter("amount");
        if (amountStr != null) {                    // форма отправлена - считаем
            BigDecimal amount = parseDecimal(amountStr);
            try {
                BigDecimal result = service.convert(from, to, amount);
                req.setAttribute("amountValue", amount);
                req.setAttribute("result", result);
            } catch (ValidationException e) {
                req.setAttribute("errorKey", e.getMessageKey());
            }
        }
        forward(req, resp, "convert.jsp", "title.convert");
    }

    private void changeLanguage(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String value = req.getParameter("value");
        if ("ru".equals(value) || "en".equals(value)) {
            req.getSession().setAttribute("lang", value);
        }
        resp.sendRedirect(backUrl(req));
    }

    // ---------------------------------------------------------------- POST

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }
        try {
            switch (action) {
                case "addRate":
                    addRate(req, resp);
                    break;
                case "addCurrency":
                    addCurrency(req, resp);
                    break;
                case "deleteRate":
                    deleteRate(req, resp);
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (DaoException e) {
            throw new ServletException(e);
        }
    }

    private void addRate(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        Integer currencyId = parseInt(req.getParameter("currencyId"));
        LocalDate date = parseDate(req.getParameter("date"));
        Integer nominal = parseInt(req.getParameter("nominal"));
        BigDecimal rate = parseDecimal(req.getParameter("rate"));
        try {
            service.saveRate(currencyId, date, nominal, rate);
            flash(req, "msg.rateSaved");
            LocalDate today = LocalDate.now();
            LocalDate from = date.isBefore(today.minusDays(DEFAULT_HISTORY_DAYS))
                    ? date : today.minusDays(DEFAULT_HISTORY_DAYS);
            resp.sendRedirect(req.getContextPath() + "/app?action=history&currencyId=" + currencyId
                    + "&from=" + from + "&to=" + today);
        } catch (ValidationException e) {
            // показываем форму снова: введённые значения берутся из ${param.*}
            req.setAttribute("errorKey", e.getMessageKey());
            req.setAttribute("currencies", service.getCurrencies());
            req.setAttribute("selectedCurrencyId", currencyId);
            req.setAttribute("today", LocalDate.now().toString());
            forward(req, resp, "addRate.jsp", "title.addRate");
        }
    }

    private void addCurrency(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, ServletException, IOException {
        try {
            Currency c = service.addCurrency(req.getParameter("code"), req.getParameter("name"));
            flash(req, "msg.currencyAdded");
            resp.sendRedirect(req.getContextPath() + "/app?action=addRateForm&currencyId=" + c.getId());
        } catch (ValidationException e) {
            req.setAttribute("errorKey", e.getMessageKey());
            forward(req, resp, "addCurrency.jsp", "title.addCurrency");
        }
    }

    private void deleteRate(HttpServletRequest req, HttpServletResponse resp)
            throws DaoException, IOException {
        Integer id = parseInt(req.getParameter("id"));
        Integer currencyId = parseInt(req.getParameter("currencyId"));
        if (id != null) {
            service.deleteRate(id);
            flash(req, "msg.rateDeleted");
        }
        String target = req.getContextPath() + "/app?action=" + (currencyId == null ? "list"
                : "history&currencyId=" + currencyId);
        resp.sendRedirect(target);
    }

    // ---------------------------------------------------------------- вспомогательные методы

    /** Передаёт управление JSP-странице из каталога WEB-INF/jsp. */
    private void forward(HttpServletRequest req, HttpServletResponse resp, String page, String titleKey)
            throws ServletException, IOException {
        req.setAttribute("pageTitleKey", titleKey);
        req.getRequestDispatcher(JSP_DIR + page).forward(req, resp);
    }

    /** Одноразовое сообщение, которое будет показано на следующей странице. */
    private void flash(HttpServletRequest req, String messageKey) {
        req.getSession().setAttribute("flashKey", messageKey);
    }

    /** Адрес возврата после смены языка: страница этого же приложения или главная. */
    private String backUrl(HttpServletRequest req) {
        String referer = req.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = new URI(referer);
                String path = uri.getPath();
                if (req.getServerName().equals(uri.getHost()) && path != null
                        && path.startsWith(req.getContextPath() + "/")) {
                    return referer;
                }
            } catch (URISyntaxException ignored) {
                // используем адрес по умолчанию
            }
        }
        return req.getContextPath() + "/app";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static Integer parseInt(String s) {
        if (s == null) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static LocalDate parseDate(String s) {
        if (s == null) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Разбирает десятичное число; допускает запятую вместо точки. */
    private static BigDecimal parseDecimal(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim().replace(',', '.');
        if (!t.matches("\\d{1,15}(\\.\\d{1,8})?")) {
            return null;
        }
        return new BigDecimal(t);
    }
}
