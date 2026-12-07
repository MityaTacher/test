package lab7.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import lab7.dao.CurrencyDao;
import lab7.dao.DaoException;
import lab7.dao.ExchangeRateDao;
import lab7.model.Currency;
import lab7.model.ExchangeRate;

/**
 * Бизнес-логика приложения "Учёт курсов валют": проверка данных,
 * операции над курсами и конвертация. Сервлет работает только с этим классом.
 */
public class CurrencyService {

    /** Код базовой валюты (все курсы заданы к рублю). */
    public static final String BASE_CODE = "RUB";

    private static final BigDecimal MAX_RATE = new BigDecimal("10000000000");
    private static final int MAX_NOMINAL = 1_000_000;

    private final CurrencyDao currencyDao;
    private final ExchangeRateDao rateDao;

    public CurrencyService(CurrencyDao currencyDao, ExchangeRateDao rateDao) {
        this.currencyDao = currencyDao;
        this.rateDao = rateDao;
    }

    public List<ExchangeRate> getLatestRates() throws DaoException {
        return rateDao.findLatest();
    }

    public List<Currency> getCurrencies() throws DaoException {
        return currencyDao.findAll();
    }

    public Currency getCurrency(int id) throws DaoException {
        return currencyDao.findById(id);
    }

    public List<ExchangeRate> getHistory(int currencyId, LocalDate from, LocalDate to) throws DaoException {
        return rateDao.findHistory(currencyId, from, to);
    }

    /** Проверяет данные и сохраняет курс (добавляет или обновляет на эту дату). */
    public void saveRate(Integer currencyId, LocalDate date, Integer nominal, BigDecimal rate)
            throws DaoException, ValidationException {
        Currency currency = (currencyId == null) ? null : currencyDao.findById(currencyId);
        if (currency == null) {
            throw new ValidationException("err.currency");
        }
        if (date == null) {
            throw new ValidationException("err.date");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("err.dateFuture");
        }
        if (nominal == null || nominal < 1 || nominal > MAX_NOMINAL) {
            throw new ValidationException("err.nominal");
        }
        if (rate == null) {
            throw new ValidationException("err.rate");
        }
        BigDecimal rounded = rate.setScale(4, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0 || rounded.compareTo(MAX_RATE) >= 0) {
            throw new ValidationException("err.rate");
        }
        rateDao.save(new ExchangeRate(0, currency, date, nominal, rounded));
    }

    /** Добавляет новую валюту после проверки кода и названия. */
    public Currency addCurrency(String code, String name) throws DaoException, ValidationException {
        String c = (code == null) ? "" : code.trim().toUpperCase(Locale.ROOT);
        if (!c.matches("[A-Z]{3}")) {
            throw new ValidationException("err.code");
        }
        String n = (name == null) ? "" : name.trim();
        if (n.isEmpty() || n.length() > 100) {
            throw new ValidationException("err.name");
        }
        if (BASE_CODE.equals(c) || currencyDao.findByCode(c) != null) {
            throw new ValidationException("err.codeExists");
        }
        return currencyDao.create(c, n);
    }

    public void deleteRate(int id) throws DaoException {
        rateDao.delete(id);
    }

    /**
     * Конвертирует сумму между валютами по последним известным курсам.
     * Рубль (RUB) можно использовать как исходную и как целевую валюту.
     */
    public BigDecimal convert(String fromCode, String toCode, BigDecimal amount)
            throws DaoException, ValidationException {
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("err.amount");
        }
        BigDecimal[] from = rateAndNominal(fromCode);
        BigDecimal[] to = rateAndNominal(toCode);
        // сумма * (курс_из / номинал_из) / (курс_в / номинал_в)
        return amount.multiply(from[0]).multiply(to[1])
                .divide(from[1].multiply(to[0]), 4, RoundingMode.HALF_UP);
    }

    /** Возвращает пару {курс, номинал} для валюты (для рубля - {1, 1}). */
    private BigDecimal[] rateAndNominal(String code) throws DaoException, ValidationException {
        if (BASE_CODE.equals(code)) {
            return new BigDecimal[]{BigDecimal.ONE, BigDecimal.ONE};
        }
        Currency currency = (code == null) ? null : currencyDao.findByCode(code);
        if (currency == null) {
            throw new ValidationException("err.currency");
        }
        ExchangeRate r = rateDao.findLatestByCurrency(currency.getId());
        if (r == null) {
            throw new ValidationException("err.noRate");
        }
        return new BigDecimal[]{r.getRate(), BigDecimal.valueOf(r.getNominal())};
    }
}
