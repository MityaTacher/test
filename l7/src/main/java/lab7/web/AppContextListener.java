package lab7.web;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import lab7.dao.CurrencyDao;
import lab7.dao.ExchangeRateDao;
import lab7.db.ConnectionPool;
import lab7.db.DbConfig;
import lab7.db.DbInitializer;
import lab7.service.CurrencyService;

/**
 * Слушатель жизненного цикла приложения: при запуске создаёт пул соединений,
 * готовит БД и кладёт сервис в контекст; при остановке закрывает пул и БД.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    /** Имя атрибута контекста, под которым хранится сервис. */
    public static final String SERVICE_ATTR = "currencyService";

    private ConnectionPool pool;
    private DbConfig config;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext ctx = event.getServletContext();
        try {
            config = DbConfig.load();
            if (config.isDerby() && System.getProperty("derby.stream.error.file") == null) {
                // журнал Derby складываем в каталог Tomcat, а не в текущую папку
                System.setProperty("derby.stream.error.file", config.getBaseDir() + "/derby.log");
            }
            pool = new ConnectionPool(config);
            CurrencyDao currencyDao = new CurrencyDao(pool);
            ExchangeRateDao rateDao = new ExchangeRateDao(pool);
            DbInitializer.init(pool, config, currencyDao, rateDao);
            ctx.setAttribute(SERVICE_ATTR, new CurrencyService(currencyDao, rateDao));
            ctx.log("Приложение запущено, БД: " + config.getUrl());
        } catch (Exception e) {
            ctx.log("ОШИБКА инициализации БД", e);
            throw new IllegalStateException("Не удалось инициализировать приложение: " + e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (pool != null) {
            pool.shutdown();
            if (config != null && config.isDerby()) {
                pool.shutdownDerby();
            }
        }
    }
}
