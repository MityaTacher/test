package lab7.db;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.Properties;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Собственная реализация пула соединений с БД.
 * <p>
 * При создании открывается фиксированное число соединений и кладётся в очередь.
 * getConnection() берёт соединение из очереди (если все заняты - ждёт до таймаута)
 * и возвращает обёртку (динамический прокси). Вызов close() у обёртки не закрывает
 * настоящее соединение, а возвращает его в пул. Поэтому с пулом можно работать
 * через try-with-resources как с обычным Connection.
 */
public class ConnectionPool {

    private final BlockingQueue<Connection> idle;
    private final String url;
    private final String user;
    private final String password;
    private final long timeoutMs;
    private final Driver driver;      // найденный драйвер; null - работаем через DriverManager
    private volatile boolean shutdown;

    public ConnectionPool(DbConfig cfg) throws SQLException {
        this.url = cfg.getUrl();
        this.user = cfg.getUser();
        this.password = cfg.getPassword();
        this.timeoutMs = cfg.getTimeoutMs();
        this.driver = findDriver(cfg);
        this.idle = new ArrayBlockingQueue<Connection>(cfg.getPoolSize());
        for (int i = 0; i < cfg.getPoolSize(); i++) {
            idle.add(openConnection());
        }
    }

    /**
     * Подготавливает драйвер JDBC. Если в настройках указан класс драйвера и он найден -
     * загружаем его (он сам зарегистрируется в DriverManager). Иначе ищем драйвер
     * автоматически среди jar-файлов приложения (механизм ServiceLoader, JDBC 4)
     * и выбираем тот, который принимает адрес подключения.
     */
    private Driver findDriver(DbConfig cfg) throws SQLException {
        if (!cfg.getDriver().isEmpty()) {
            try {
                Class.forName(cfg.getDriver());
                return null;
            } catch (ClassNotFoundException e) {
                // класс не найден - попробуем найти драйвер автоматически
            }
        }
        Iterator<Driver> it = ServiceLoader.load(Driver.class, ConnectionPool.class.getClassLoader()).iterator();
        for (int attempt = 0; attempt < 50; attempt++) {
            try {
                if (!it.hasNext()) {
                    break;
                }
                Driver d = it.next();
                if (d.acceptsURL(url)) {
                    return d;
                }
            } catch (ServiceConfigurationError | SQLException e) {
                // неисправный драйвер пропускаем
            }
        }
        throw new SQLException("Не найден драйвер JDBC для адреса " + url
                + " (положите jar-файл драйвера в WEB-INF/lib)");
    }

    /** Открывает новое физическое соединение. */
    private Connection openConnection() throws SQLException {
        Properties props = new Properties();
        if (!user.isEmpty()) {
            props.setProperty("user", user);
            props.setProperty("password", password);
        }
        if (driver != null) {
            Connection c = driver.connect(url, props);
            if (c == null) {
                throw new SQLException("Драйвер не принял адрес подключения: " + url);
            }
            return c;
        }
        return DriverManager.getConnection(url, props);
    }

    /** Берёт соединение из пула. Его нужно вернуть вызовом close(). */
    public Connection getConnection() throws SQLException {
        if (shutdown) {
            throw new SQLException("Пул соединений закрыт");
        }
        Connection real;
        try {
            real = idle.poll(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Ожидание соединения прервано", e);
        }
        if (real == null) {
            throw new SQLException("Нет свободных соединений в пуле (истёк таймаут ожидания)");
        }
        try {
            if (real.isClosed()) {          // соединение могло "умереть" - открываем заново
                real = openConnection();
            }
        } catch (SQLException e) {
            idle.offer(real);               // не теряем место в пуле
            throw e;
        }
        return wrap(real);
    }

    /** Создаёт обёртку, у которой close() возвращает соединение в пул. */
    private Connection wrap(final Connection real) {
        InvocationHandler handler = new InvocationHandler() {
            private boolean closed = false;

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                if ("close".equals(name)) {
                    if (!closed) {
                        closed = true;
                        release(real);
                    }
                    return null;
                }
                if ("isClosed".equals(name)) {
                    return closed || real.isClosed();
                }
                if (closed) {
                    throw new SQLException("Соединение уже возвращено в пул");
                }
                try {
                    return method.invoke(real, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
        };
        return (Connection) Proxy.newProxyInstance(ConnectionPool.class.getClassLoader(),
                new Class<?>[]{Connection.class}, handler);
    }

    /** Возвращает соединение в пул, предварительно приводя его в исходное состояние. */
    private void release(Connection real) {
        try {
            if (!real.isClosed() && !real.getAutoCommit()) {
                real.rollback();
                real.setAutoCommit(true);
            }
        } catch (SQLException e) {
            closeQuietly(real);             // соединение испорчено, при следующем взятии откроем новое
        }
        if (shutdown) {
            closeQuietly(real);
        } else {
            idle.offer(real);
        }
    }

    /** Закрывает все свободные соединения (вызывается при остановке приложения). */
    public void shutdown() {
        shutdown = true;
        Connection c;
        while ((c = idle.poll()) != null) {
            closeQuietly(c);
        }
    }

    /** Штатно останавливает встроенную Derby (она всегда сообщает об этом исключением). */
    public void shutdownDerby() {
        try {
            if (driver != null) {
                driver.connect("jdbc:derby:;shutdown=true", new Properties());
            } else {
                DriverManager.getConnection("jdbc:derby:;shutdown=true");
            }
        } catch (SQLException expected) {
            // нормальная ситуация при остановке Derby
        }
    }

    private static void closeQuietly(Connection c) {
        try {
            c.close();
        } catch (SQLException ignored) {
            // ничего не делаем
        }
    }
}
