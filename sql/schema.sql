-- Reference schema only - Hibernate ddl-auto=update creates this automatically
-- (application.properties uses createDatabaseIfNotExist=true, so the database
-- itself is also created automatically on first run).

CREATE DATABASE IF NOT EXISTS TESTDB;

USE TESTDB;

CREATE TABLE IF NOT EXISTS CARD_ACCOUNT (
    ID                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    CARD_NUMBER         VARCHAR(19)   NOT NULL UNIQUE,
    CARD_HOLDER_NAME    VARCHAR(100)  NOT NULL,
    CARD_TYPE           VARCHAR(20)   NOT NULL,
    CARD_STATUS         VARCHAR(20)   NOT NULL,
    EXPIRY_DATE         DATE          NOT NULL,
    CREDIT_LIMIT        DECIMAL(15,2),
    CURRENCY            VARCHAR(3),
    CREATED_DATE        DATETIME,
    UPDATED_DATE        DATETIME
);
