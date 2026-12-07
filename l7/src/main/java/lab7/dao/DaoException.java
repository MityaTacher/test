package lab7.dao;

/**
 * Ошибка уровня доступа к данным (обёртка над SQLException).
 */
public class DaoException extends Exception {

    private static final long serialVersionUID = 1L;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
