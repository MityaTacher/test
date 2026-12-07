package lab7.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Настройки подключения к БД из файла db.properties (лежит в WEB-INF/classes).
 * В значениях можно использовать ${catalina.base} - каталог Tomcat.
 */
public class DbConfig {

    private final String driver;
    private final String url;
    private final String user;
    private final String password;
    private final int poolSize;
    private final long timeoutMs;
    private final String baseDir;

    private DbConfig(Properties p) {
        String base = System.getProperty("catalina.base");
        if (base == null) {
            base = System.getProperty("user.home");
        }
        this.baseDir = base.replace('\\', '/');
        this.driver = p.getProperty("db.driver", "").trim();
        this.url = p.getProperty("db.url", "").trim().replace("${catalina.base}", baseDir);
        this.user = p.getProperty("db.user", "").trim();
        this.password = p.getProperty("db.password", "").trim();
        this.poolSize = Integer.parseInt(p.getProperty("db.pool.size", "5").trim());
        this.timeoutMs = Long.parseLong(p.getProperty("db.pool.timeout.ms", "5000").trim());
    }

    /** Загружает настройки из classpath. */
    public static DbConfig load() throws IOException {
        Properties p = new Properties();
        try (InputStream in = DbConfig.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IOException("Не найден файл db.properties");
            }
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return new DbConfig(p);
    }

    public String getDriver() {
        return driver;
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public int getPoolSize() {
        return poolSize;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public String getBaseDir() {
        return baseDir;
    }

    /** true, если используется встроенная СУБД Apache Derby. */
    public boolean isDerby() {
        return url.startsWith("jdbc:derby:");
    }
}
