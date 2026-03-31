-- Stock Feed Batch Service – database schema
-- Drops and recreates the main data table on every application startup.
-- Controlled by: spring.sql.init.mode=always in application.properties

DROP TABLE IF EXISTS dj_index_data;

CREATE TABLE dj_index_data (
    id                                  BIGINT       NOT NULL PRIMARY KEY AUTO_INCREMENT,
    trading_qtr                         INT,
    stock_ticker                        VARCHAR(10),
    trading_date                        TIMESTAMP,
    day_opening                         DOUBLE,
    day_high                            DOUBLE,
    day_low                             DOUBLE,
    day_closing                         DOUBLE,
    day_volume                          BIGINT,
    percent_change_price                DOUBLE,
    percent_change_volume_over_last_week DOUBLE,
    previous_week_volume                BIGINT,
    next_week_opening                   DOUBLE,
    next_week_closing                   DOUBLE,
    percent_change_next_week_price      DOUBLE,
    days_to_next_dividend               INT,
    percent_return_next_dividend        DOUBLE
);
