package lab7.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Курс валюты к рублю на определённую дату (таблица exchange_rate).
 * Курс задаётся за "nominal" единиц валюты (например, 100 иен = 60 руб.).
 */
public class ExchangeRate {

    private int id;
    private Currency currency;
    private LocalDate rateDate;
    private int nominal;
    private BigDecimal rate;

    public ExchangeRate() {
    }

    public ExchangeRate(int id, Currency currency, LocalDate rateDate, int nominal, BigDecimal rate) {
        this.id = id;
        this.currency = currency;
        this.rateDate = rateDate;
        this.nominal = nominal;
        this.rate = rate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public LocalDate getRateDate() {
        return rateDate;
    }

    public void setRateDate(LocalDate rateDate) {
        this.rateDate = rateDate;
    }

    public int getNominal() {
        return nominal;
    }

    public void setNominal(int nominal) {
        this.nominal = nominal;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    @Override
    public String toString() {
        return "ExchangeRate [id=" + id + ", currency=" + currency + ", rateDate=" + rateDate
                + ", nominal=" + nominal + ", rate=" + rate + "]";
    }
}
