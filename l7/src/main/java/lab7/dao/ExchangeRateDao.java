package lab7.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lab7.db.ConnectionPool;
import lab7.model.Currency;
import lab7.model.ExchangeRate;

/**
 * Доступ к таблице курсов валют через JDBC. Соединения берутся из пула.
 */
public class ExchangeRateDao {

    /** Общая часть запроса: курс вместе с данными валюты. */
    private static final String SELECT_BASE =
            "SELECT r.id, r.rate_date, r.nominal, r.rate, c.id AS cur_id, c.code, c.name "
            + "FROM exchange_rate r JOIN currency c ON c.id = r.currency_id ";

    private final ConnectionPool pool;

    public ExchangeRateDao(ConnectionPool pool) {
        this.pool = pool;
    }

    /** Самые свежие курсы по каждой валюте. */
    public List<ExchangeRate> findLatest() throws DaoException {
        String sql = SELECT_BASE
                + "WHERE r.rate_date = (SELECT MAX(r2.rate_date) FROM exchange_rate r2 "
                + "WHERE r2.currency_id = r.currency_id) ORDER BY c.code";
        try (Connection cn = pool.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readAll(rs);
        } catch (SQLException e) {
            throw new DaoException("Не удалось получить текущие курсы", e);
        }
    }

    /** Самый свежий курс указанной валюты или null, если курсов нет. */
    public ExchangeRate findLatestByCurrency(int currencyId) throws DaoException {
        String sql = SELECT_BASE
                + "WHERE r.currency_id = ? AND r.rate_date = "
                + "(SELECT MAX(r2.rate_date) FROM exchange_rate r2 WHERE r2.currency_id = ?)";
        try (Connection cn = pool.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, currencyId);
            ps.setInt(2, currencyId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ExchangeRate> list = readAll(rs);
                return list.isEmpty() ? null : list.get(0);
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось получить последний курс валюты", e);
        }
    }

    /** История курсов валюты за период (включительно), сначала новые. */
    public List<ExchangeRate> findHistory(int currencyId, LocalDate from, LocalDate to) throws DaoException {
        String sql = SELECT_BASE
                + "WHERE r.currency_id = ? AND r.rate_date BETWEEN ? AND ? ORDER BY r.rate_date DESC";
        try (Connection cn = pool.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, currencyId);
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                return readAll(rs);
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось получить историю курсов", e);
        }
    }

    /**
     * Сохраняет курс: если на эту дату для этой валюты курс уже есть - обновляет,
     * иначе добавляет. Выполняется в одной транзакции.
     */
    public void save(ExchangeRate r) throws DaoException {
        try (Connection cn = pool.getConnection()) {
            cn.setAutoCommit(false);
            try {
                Integer existingId = null;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT id FROM exchange_rate WHERE currency_id = ? AND rate_date = ?")) {
                    ps.setInt(1, r.getCurrency().getId());
                    ps.setDate(2, Date.valueOf(r.getRateDate()));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingId = rs.getInt(1);
                        }
                    }
                }
                if (existingId != null) {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE exchange_rate SET nominal = ?, rate = ? WHERE id = ?")) {
                        ps.setInt(1, r.getNominal());
                        ps.setBigDecimal(2, r.getRate());
                        ps.setInt(3, existingId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO exchange_rate (currency_id, rate_date, nominal, rate) VALUES (?, ?, ?, ?)")) {
                        ps.setInt(1, r.getCurrency().getId());
                        ps.setDate(2, Date.valueOf(r.getRateDate()));
                        ps.setInt(3, r.getNominal());
                        ps.setBigDecimal(4, r.getRate());
                        ps.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DaoException("Не удалось сохранить курс", e);
        }
    }

    /** Удаляет курс по идентификатору. */
    public void delete(int id) throws DaoException {
        try (Connection cn = pool.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM exchange_rate WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Не удалось удалить курс", e);
        }
    }

    private List<ExchangeRate> readAll(ResultSet rs) throws SQLException {
        List<ExchangeRate> list = new ArrayList<ExchangeRate>();
        while (rs.next()) {
            Currency c = new Currency(rs.getInt("cur_id"), rs.getString("code"), rs.getString("name"));
            list.add(new ExchangeRate(rs.getInt("id"), c, rs.getDate("rate_date").toLocalDate(),
                    rs.getInt("nominal"), rs.getBigDecimal("rate")));
        }
        return list;
    }
}
