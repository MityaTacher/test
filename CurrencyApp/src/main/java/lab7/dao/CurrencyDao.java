package lab7.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lab7.db.ConnectionPool;
import lab7.model.Currency;

/**
 * Доступ к таблице валют через JDBC. Соединения берутся из пула.
 * Все запросы параметризованные (PreparedStatement).
 */
public class CurrencyDao {

    private final ConnectionPool pool;

    public CurrencyDao(ConnectionPool pool) {
        this.pool = pool;
    }

    /** Все валюты, отсортированные по коду. */
    public List<Currency> findAll() throws DaoException {
        String sql = "SELECT id, code, name FROM currency ORDER BY code";
        try (Connection cn = pool.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Currency> list = new ArrayList<Currency>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DaoException("Не удалось получить список валют", e);
        }
    }

    /** Валюта по идентификатору или null. */
    public Currency findById(int id) throws DaoException {
        String sql = "SELECT id, code, name FROM currency WHERE id = ?";
        try (Connection cn = pool.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось найти валюту по id", e);
        }
    }

    /** Валюта по коду или null. */
    public Currency findByCode(String code) throws DaoException {
        String sql = "SELECT id, code, name FROM currency WHERE code = ?";
        try (Connection cn = pool.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось найти валюту по коду", e);
        }
    }

    /** Добавляет валюту и возвращает её с присвоенным id. */
    public Currency create(String code, String name) throws DaoException {
        String sql = "INSERT INTO currency (code, name) VALUES (?, ?)";
        try (Connection cn = pool.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new Currency(id, code, name);
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось добавить валюту " + code, e);
        }
    }

    private Currency map(ResultSet rs) throws SQLException {
        return new Currency(rs.getInt("id"), rs.getString("code"), rs.getString("name"));
    }
}
