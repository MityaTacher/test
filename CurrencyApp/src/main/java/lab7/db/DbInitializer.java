package lab7.db;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import lab7.dao.CurrencyDao;
import lab7.dao.DaoException;
import lab7.dao.ExchangeRateDao;
import lab7.model.Currency;
import lab7.model.ExchangeRate;

/**
 * Подготовка БД при первом запуске: создание таблиц (для Derby)
 * и заполнение демонстрационными данными, если таблица валют пуста.
 */
public final class DbInitializer {

    private static final String DDL_CURRENCY =
            "CREATE TABLE currency ("
            + "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), "
            + "code VARCHAR(3) NOT NULL, "
            + "name VARCHAR(100) NOT NULL, "
            + "PRIMARY KEY (id), "
            + "CONSTRAINT uq_currency_code UNIQUE (code))";

    private static final String DDL_RATE =
            "CREATE TABLE exchange_rate ("
            + "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), "
            + "currency_id INTEGER NOT NULL, "
            + "rate_date DATE NOT NULL, "
            + "nominal INTEGER NOT NULL, "
            + "rate DECIMAL(14,4) NOT NULL, "
            + "PRIMARY KEY (id), "
            + "CONSTRAINT fk_rate_currency FOREIGN KEY (currency_id) REFERENCES currency (id) ON DELETE CASCADE, "
            + "CONSTRAINT uq_rate UNIQUE (currency_id, rate_date))";

    /** Демонстрационные данные: код, название, номинал, примерный курс в рублях. */
    private static final Object[][] SEED = {
        {"USD", "Доллар США", 1, "90.5000"},
        {"EUR", "Евро", 1, "98.2000"},
        {"GBP", "Фунт стерлингов", 1, "114.3000"},
        {"CNY", "Китайский юань", 1, "12.4500"},
        {"CHF", "Швейцарский франк", 1, "103.4000"},
        {"JPY", "Японская иена", 100, "59.8000"},
        {"KZT", "Казахстанский тенге", 100, "17.6000"},
        {"TRY", "Турецкая лира", 10, "26.1000"}
    };

    private DbInitializer() {
    }

    public static void init(ConnectionPool pool, DbConfig cfg, CurrencyDao currencyDao,
                            ExchangeRateDao rateDao) throws SQLException, DaoException {
        if (cfg.isDerby()) {
            createDerbySchema(pool);
        }
        if (currencyDao.findAll().isEmpty()) {
            seed(currencyDao, rateDao);
        }
    }

    /** Создаёт таблицы, если их ещё нет (для MySQL используйте sql/mysql-schema.sql). */
    private static void createDerbySchema(ConnectionPool pool) throws SQLException {
        try (Connection cn = pool.getConnection()) {
            if (!tableExists(cn, "CURRENCY")) {
                try (Statement st = cn.createStatement()) {
                    st.execute(DDL_CURRENCY);
                }
            }
            if (!tableExists(cn, "EXCHANGE_RATE")) {
                try (Statement st = cn.createStatement()) {
                    st.execute(DDL_RATE);
                }
            }
        }
    }

    private static boolean tableExists(Connection cn, String tableName) throws SQLException {
        try (ResultSet rs = cn.getMetaData().getTables(null, null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    /** Добавляет валюты и курсы за последние 7 дней (значения слегка "колеблются"). */
    private static void seed(CurrencyDao currencyDao, ExchangeRateDao rateDao) throws DaoException {
        LocalDate today = LocalDate.now();
        int idx = 0;
        for (Object[] row : SEED) {
            Currency c = currencyDao.create((String) row[0], (String) row[1]);
            int nominal = (Integer) row[2];
            BigDecimal base = new BigDecimal((String) row[3]);
            for (int d = 6; d >= 0; d--) {
                int delta = ((d * 7 + idx * 3) % 11) - 5;       // от -5 до +5
                BigDecimal rate = base.multiply(BigDecimal.valueOf(500 + delta))
                        .divide(BigDecimal.valueOf(500), 4, RoundingMode.HALF_UP);
                rateDao.save(new ExchangeRate(0, c, today.minusDays(d), nominal, rate));
            }
            idx++;
        }
    }
}
