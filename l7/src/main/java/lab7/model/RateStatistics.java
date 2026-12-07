package lab7.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Статистика курса за период: минимум, максимум, среднее (за 1 единицу валюты).
 */
public class RateStatistics {

    private final int count;
    private final BigDecimal min;
    private final BigDecimal max;
    private final BigDecimal avg;

    private RateStatistics(int count, BigDecimal min, BigDecimal max, BigDecimal avg) {
        this.count = count;
        this.min = min;
        this.max = max;
        this.avg = avg;
    }

    /** Считает статистику по списку курсов; для пустого списка возвращает null. */
    public static RateStatistics of(List<ExchangeRate> rates) {
        if (rates == null || rates.isEmpty()) {
            return null;
        }
        BigDecimal min = null;
        BigDecimal max = null;
        BigDecimal sum = BigDecimal.ZERO;
        for (ExchangeRate r : rates) {
            // приводим курс к цене одной единицы валюты
            BigDecimal v = r.getRate().divide(BigDecimal.valueOf(r.getNominal()), 6, RoundingMode.HALF_UP);
            if (min == null || v.compareTo(min) < 0) {
                min = v;
            }
            if (max == null || v.compareTo(max) > 0) {
                max = v;
            }
            sum = sum.add(v);
        }
        BigDecimal avg = sum.divide(BigDecimal.valueOf(rates.size()), 6, RoundingMode.HALF_UP);
        return new RateStatistics(rates.size(), min, max, avg);
    }

    public int getCount() {
        return count;
    }

    public BigDecimal getMin() {
        return min;
    }

    public BigDecimal getMax() {
        return max;
    }

    public BigDecimal getAvg() {
        return avg;
    }
}
