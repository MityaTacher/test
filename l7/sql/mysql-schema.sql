-- Схема для MySQL (используйте, только если выбрали MySQL вместо Derby).
CREATE DATABASE IF NOT EXISTS currencydb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE currencydb;

CREATE TABLE IF NOT EXISTS currency (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(3)   NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exchange_rate (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    currency_id INT           NOT NULL,
    rate_date   DATE          NOT NULL,
    nominal     INT           NOT NULL,
    rate        DECIMAL(14,4) NOT NULL,
    CONSTRAINT fk_rate_currency FOREIGN KEY (currency_id) REFERENCES currency (id) ON DELETE CASCADE,
    CONSTRAINT uq_rate UNIQUE (currency_id, rate_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
